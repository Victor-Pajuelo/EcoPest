import { parseTemplate } from '@angular/compiler';
import fs from 'node:fs';
import path from 'node:path';
import ts from 'typescript';

const files = fs.readdirSync('src', { recursive: true });
const catalog = fs.readFileSync('src/app/services/english.ts', 'utf8');
const english = JSON.parse(catalog.slice(catalog.indexOf('{'), catalog.lastIndexOf('}') + 1));
const issues = new Set();
const exemptText = new Set(['EcoPest', 'GitHub', 'Trello', 'English (US)', 'Español', '°C']);
const textAttributes = new Set(['label', 'title', 'alt', 'aria-label', 'data-label', 'placeholder', 'matTooltip']);
const tsLabels = new Set(['mensaje', 'mensajePronostico', 'viewValue', 'title', 'titulo', 'texto', 'label']);

function checkKey(file, text) {
  if (typeof text === 'string' && /\p{L}/u.test(text) && !Object.hasOwn(english, text)) {
    issues.add(file + ' · falta traducción: ' + text);
  }
}

function template(file, source) {
  function inspectExpression(expression, translated = false) {
    if (!expression) return;
    switch (expression.constructor.name) {
      case 'ASTWithSource':
        inspectExpression(expression.ast, translated);
        break;
      case 'BindingPipe':
        inspectExpression(expression.exp, expression.name === 'translate' || translated);
        break;
      case 'Interpolation':
        for (const item of expression.expressions) inspectExpression(item, translated);
        break;
      case 'Conditional':
        inspectExpression(expression.trueExp, translated);
        inspectExpression(expression.falseExp, translated);
        break;
      case 'Binary':
        if (['+', '||', '??'].includes(expression.operation)) {
          inspectExpression(expression.left, translated);
          inspectExpression(expression.right, translated);
        }
        break;
      case 'LiteralPrimitive':
        if (translated) checkKey(file, expression.value);
        else if (typeof expression.value === 'string' && /\p{L}/u.test(expression.value) && !exemptText.has(expression.value)) {
          issues.add(file + ' · texto fijo en expresión: ' + expression.value);
        }
        break;
    }
  }
  function visit(nodes, icon = false) {
    for (const node of nodes ?? []) {
      if (!icon && node.constructor.name === 'Text') {
        const text = node.value.trim();
        if (/\p{L}/u.test(text) && !exemptText.has(text)) issues.add(file + ' · texto fijo: ' + text);
      }
      if (!icon && node.constructor.name === 'BoundText') inspectExpression(node.value);
      for (const attribute of node.attributes ?? []) {
        if (textAttributes.has(attribute.name) && attribute.value) issues.add(file + ' · atributo fijo: ' + attribute.value);
      }
      for (const input of node.inputs ?? []) {
        if (textAttributes.has(input.name)) inspectExpression(input.value);
      }
      visit(node.children, node.name === 'mat-icon');
      visit(node.branches, icon);
      visit(node.cases, icon);
      if (node.empty) visit([node.empty], icon);
    }
  }
  const parsed = parseTemplate(source, file);
  for (const error of parsed.errors ?? []) issues.add(file + ' · ' + error.msg);
  visit(parsed.nodes);
}

function typescript(file, source) {
  const parsed = ts.createSourceFile(file, source, ts.ScriptTarget.Latest, true, ts.ScriptKind.TS);
  function keys(expression) {
    if (!expression) return;
    if (ts.isStringLiteralLike(expression)) checkKey(file, expression.text);
    else if (ts.isConditionalExpression(expression)) {
      keys(expression.whenTrue);
      keys(expression.whenFalse);
    } else if (ts.isBinaryExpression(expression) && expression.operatorToken.kind === ts.SyntaxKind.PlusToken) {
      keys(expression.left);
      keys(expression.right);
    }
  }
  function visit(node) {
    if (ts.isPropertyAssignment(node) || ts.isPropertyDeclaration(node)) {
      const name = node.name?.getText(parsed);
      if (name === 'template' && node.initializer && ts.isStringLiteralLike(node.initializer)) template(file, node.initializer.text);
      if (tsLabels.has(name)) keys(node.initializer);
    }
    if (ts.isBinaryExpression(node) && node.operatorToken.kind === ts.SyntaxKind.EqualsToken &&
        ts.isPropertyAccessExpression(node.left) && tsLabels.has(node.left.name.text)) keys(node.right);
    if (ts.isCallExpression(node) && ts.isPropertyAccessExpression(node.expression) &&
        node.expression.name.text === 'translate') keys(node.arguments[0]);
    ts.forEachChild(node, visit);
  }
  visit(parsed);
}

for (const entry of files) {
  const file = path.join('src', entry);
  if (entry.endsWith('.html') && entry !== 'index.html') template(file, fs.readFileSync(file, 'utf8'));
  if (entry.endsWith('.ts') && !entry.endsWith('.spec.ts')) typescript(file, fs.readFileSync(file, 'utf8'));
}
for (const issue of [...issues].sort()) console.error(issue);
console.log(issues.size + ' incidencias de traducción');
process.exitCode = issues.size ? 1 : 0;
