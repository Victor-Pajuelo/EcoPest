import { createRequire } from 'node:module';
import assert from 'node:assert/strict';
import { mkdir, writeFile } from 'node:fs/promises';

const require = createRequire(import.meta.url);
const { chromium } = require(process.env.ECOPEST_PLAYWRIGHT ?? 'playwright');
const origin = 'http://localhost:4200';
const api = 'http://localhost:8080';
assert.equal(process.env.ECOPEST_DEMO_CONFIRMED, 'yes', 'Usa únicamente las cuentas y la base demo');
const output = process.env.ECOPEST_QA_EVIDENCE ?? '.';
const browser = await chromium.launch({ channel: 'msedge' });
const results = {};
const verified = (hu, ...criteria) => { results[hu] = criteria; };
await mkdir(output, {recursive:true});
try {
  const page = await browser.newPage({viewport:{width:390,height:850}});
  await page.goto(origin + '/');
  await page.waitForURL(origin + '/inicio');
  await page.getByRole('heading', {name: /controla plagas/i}).first().waitFor();
  await page.getByRole('link',{name:/iniciar sesión/i}).first().waitFor();
  assert.equal(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth), true);
  await page.screenshot({path:output+'/HU136-inicio-390.png',fullPage:true});
  verified('HU136','CA01','CA02');
  await page.close();

  for (const role of ['ADMIN','SUPERVISOR','TESTER','CLIENTE']) {
    const view = await browser.newPage({viewport:{width:1366,height:850}});
    view.setDefaultTimeout(9000);
    try {
      const username = role.toLowerCase()+'@ecopest.example';
      const password = 'EcoPestDemo2026!';
      const login = await view.request.post(api + '/login', {data:{username,password}});
      assert.equal(login.status(),200);
      const session = await login.json();
      assert.equal(session.username,username);
      const claims = JSON.parse(Buffer.from(session.token.split('.')[1], 'base64url').toString());
      assert.ok(JSON.stringify(claims).includes(role));
      const headers = {Authorization:'Bearer '+session.token};
      for (const endpoint of ['business-entities','incidents','inspections','evidence','recommendations','weather-data']) {
        assert.ok(Array.isArray(await (await view.request.get(api+'/api/'+endpoint,{headers})).json()));
      }
      if (role === 'CLIENTE') {
        assert.equal((await view.request.get(api+'/api/incidents')).status(),401);
        assert.equal((await view.request.get(api+'/api/roles',{headers})).status(),403);
      }
      await view.goto(origin+'/login');
      await view.locator('input[formcontrolname="username"]').fill(username);
      await view.locator('input[formcontrolname="password"]').fill(password);
      await view.locator('button[type=submit]').click();
      await view.waitForURL(origin+'/');
      await view.goto(origin+'/dashboard');
      const menu = view.getByRole('navigation',{name:'Navegación principal'});
      await menu.getByRole('button',{name:'Operación',exact:true}).click();
      for (const label of ['Inspecciones','Incidentes','Evidencias','Recomendaciones','Clima']) {
        await view.getByRole('menuitem',{name:new RegExp(label+'$')}).waitFor();
      }
      await view.screenshot({path:output+'/HU135-menu-'+role.toLowerCase()+'.png'});
      await view.keyboard.press('Escape');
      assert.equal(await menu.getByRole('button',{name:'Administración',exact:true}).count(), Number(role==='ADMIN'));
      if (role === 'ADMIN') {
        for (const [hu,module,label,term] of [
          ['HU89','empresas','empresas','Almacén Lima'],
          ['HU93','roles','roles','ROLE_SUPERVISOR'],
          ['HU97','usuarios','usuarios','Demo SUPERVISOR'],
          ['HU101','plagas','plagas','Cucaracha'],
          ['HU109','incidentes','incidentes','Avistamiento cerca de un desagüe']
        ]) {
          await view.goto(origin+'/'+module+'/listar');
          const search = view.getByRole('searchbox',{name:'Buscar '+label});
          const rows = view.locator('tr[mat-row]');
          await rows.first().waitFor();
          assert.ok(await rows.count()>1);
          await search.fill(term);
          assert.equal(await rows.count(),1);
          assert.match(await rows.first().innerText(),new RegExp(term,'i'));
          await search.fill('criterio-sin-coincidencias-10');
          assert.equal(await rows.count(),0);
          await view.getByText(new RegExp('No se encontraron '+label)).waitFor();
          await view.screenshot({path:output+'/'+hu+'-sin-resultados.png'});
          verified(hu,'CA01','CA02');
        }
        for (const scenario of [
          { module: 'roles', endpoint: 'roles', key: 'idRole', create: 'HU94', remove: 'HU96' },
          { module: 'plagas', endpoint: 'pest-types', key: 'idPestType', create: 'HU102', edit: 'HU103', remove: 'HU104' },
        ]) {
          const { module, endpoint, key } = scenario;
          const resourceUrl = api + '/api/' + endpoint;
          const name = module === 'roles' ? 'ROLE_HU10_' + Date.now() : 'Plaga temporal HU10 ' + Date.now();
          const form = view.locator('form');
          const nameInput = form.locator('[formcontrolname="name"]');
          const description = form.locator('[formcontrolname="description"]');
          const create = form.getByRole('button', { name: 'Registrar', exact: true });
          let createdId;
          try {
            await view.goto(origin + '/' + module + '/insertar');
            let requests = 0;
            const countCreate = request => {
              if (request.method() === 'POST' && request.url() === resourceUrl) requests++;
            };
            view.on('request', countCreate);
            await create.click();
            await form.getByText('Este campo es obligatorio').first().waitFor();
            assert.equal(requests, 0);
            view.off('request', countCreate);
            await nameInput.fill(name);
            await description.fill('Descripción de aceptación');
            if (scenario.edit) {
              await form.locator('mat-select[formcontrolname="riskLevel"]').click();
              await view.getByRole('option', { name: 'Alto', exact: true }).click();
            }
            const saved = view.waitForResponse(r => r.request().method() === 'POST' && r.url() === resourceUrl);
            await create.click();
            const response = await saved;
            assert.equal(response.status(), 201);
            createdId = (await response.json())[key];
            await view.goto(origin + '/' + module + '/listar');
            const search = view.getByRole('searchbox', { name: 'Buscar ' + module });
            await search.fill(name);
            const row = view.locator('tr[mat-row]').filter({ hasText: name });
            await row.waitFor();
            verified(scenario.create, 'CA01', 'CA02');
            if (scenario.edit) {
              await row.getByRole('link', { name: 'Editar', exact: true }).click();
              await view.waitForFunction(expected => document.querySelector('[formcontrolname="name"]')?.value === expected, name);
              assert.equal(await description.inputValue(), 'Descripción de aceptación');
              assert.match(await form.locator('mat-select[formcontrolname="riskLevel"]').innerText(), /alto/i);
              await description.fill('Descripción actualizada');
              await form.getByRole('button', { name: 'Actualizar', exact: true }).click();
              await view.waitForURL(origin + '/' + module + '/listar');
              await search.fill(name);
              await row.getByText('Descripción actualizada', { exact: true }).waitFor();
              verified(scenario.edit, 'CA01', 'CA02');
            }
            await row.getByRole('button', { name: 'Eliminar', exact: true }).click();
            const dialog = view.getByRole('dialog');
            await dialog.waitFor();
            await dialog.getByRole('button', { name: 'Eliminar', exact: true }).click();
            await row.waitFor({ state: 'hidden' });
            assert.equal((await view.request.get(resourceUrl + '/' + createdId, { headers })).status(), 404);
            createdId = undefined;
            if (module === 'roles') {
              await search.fill('ROLE_ADMIN');
              const used = view.locator('tr[mat-row]').filter({ hasText: 'ROLE_ADMIN' });
              await used.getByRole('button', { name: 'Eliminar', exact: true }).click();
              await dialog.getByRole('button', { name: 'Eliminar', exact: true }).click();
              await view.getByText('No se pudo eliminar: el registro está siendo usado por otro.', { exact: true }).waitFor();
            }
            verified(scenario.remove, 'CA01', 'CA02');
          } finally {
            if (createdId) await view.request.delete(resourceUrl + '/' + createdId, { headers });
          }
        }
      }
      await view.goto(origin+'/empresas/insertar');
      if (role === 'CLIENTE') {
        await view.waitForURL(origin+'/');
      } else {
        await view.locator('input[formcontrolname="name"]').waitFor();
      }
      if (role === 'TESTER') {
        const old = await (await view.request.get(api+'/api/business-entities',{headers})).json();
        for (const company of old.filter(x=>x.name.startsWith('Empresa temporal HU10 '))) {
          assert.equal((await view.request.delete(api+'/api/business-entities/'+company.idBusinessEntity,{headers})).status(),204);
        }
        const selector = name => view.locator('input[formcontrolname="'+name+'"]');
        const form = view.locator('form');
        const name = 'Empresa temporal HU10 '+Date.now();
        const register = form.getByRole('button',{name:'Registrar',exact:true});
        await register.click();
        await form.getByText('Este campo es obligatorio').first().waitFor();
        assert.equal(new URL(view.url()).pathname,'/empresas/insertar');
        await selector('name').fill(name);
        await selector('type').fill('EMPRESA');
        await selector('latitude').fill('91');
        await selector('longitude').fill('-77.0428');
        await register.click();
        await form.getByText('El formato no es válido').waitFor();
        await selector('latitude').fill('-12.0464');
        await selector('longitude').fill('181');
        await register.click();
        await form.getByText('El formato no es válido').waitFor();
        await selector('longitude').fill('-77.0428');
        const saved = view.waitForResponse(r=>r.request().method()==='POST'&&r.url().endsWith('/api/business-entities'));
        await register.click();
        assert.equal((await saved).status(),201);
        await view.getByText('Registro guardado correctamente!!',{exact:true}).waitFor();
        await view.goto(origin+'/empresas/listar');
        const row = view.locator('tr[mat-row]').filter({hasText:name});
        await row.waitFor();
        verified('HU90','CA01','CA02');
        await row.getByRole('link',{name:'Editar',exact:true}).click();
        await selector('name').waitFor();
        await view.waitForFunction(needle=>document.querySelector('input[formcontrolname="name"]').value===needle,name);
        assert.equal(await selector('type').inputValue(),'EMPRESA');
        assert.equal(await selector('latitude').inputValue(),'-12.0464');
        assert.equal(await selector('longitude').inputValue(),'-77.0428');
        const updated = name+' actualizada';
        await selector('name').fill(updated);
        await form.getByRole('button',{name:'Actualizar',exact:true}).click();
        await view.waitForURL(origin+'/empresas/listar');
        const edited = view.locator('tr[mat-row]').filter({hasText:updated});
        await edited.waitFor();
        verified('HU91','CA01','CA02');
        await edited.getByRole('link',{name:'Ver detalle',exact:true}).click();
        await view.getByText('-12.0464, -77.0428',{exact:true}).waitFor();
        verified('HU134','CA01','CA02');
        await view.goto(origin+'/empresas/listar');
        await edited.waitFor();
        await edited.getByRole('button',{name:'Eliminar',exact:true}).click();
        await view.getByRole('dialog').getByRole('button',{name:'Eliminar',exact:true}).click();
        await edited.waitFor({state:'hidden'});
        const used = view.locator('tr[mat-row]').filter({hasText:'Almacén Lima'});
        await used.getByRole('button',{name:'Eliminar',exact:true}).click();
        await view.getByRole('dialog').getByRole('button',{name:'Eliminar',exact:true}).click();
        await view.getByText('No se pudo eliminar: el registro está siendo usado por otro.',{exact:true}).waitFor();
        verified('HU92','CA01','CA02');
      }
      await view.goto(origin+'/dashboard');
      await menu.getByRole('button',{name:'Cerrar sesión',exact:true}).click();
      await view.waitForURL(origin+'/login');
      await view.goto(origin+'/dashboard');
      await view.waitForURL(url=>url.pathname==='/login');
    } finally {
      await view.close();
    }
  }
  verified('HU135','CA01','CA02');
  verified('HU125','CA01','CA02');
  const request = await browser.newContext();
  for(const username of ['admin@ecopest.example','ausente@ecopest.example']) {
    const response = await request.request.post(api+'/login',{data:{username,password:'contraseña incorrecta'}});
    assert.equal(response.status(),401);
  }
  await request.close();
  verified('HU56','CA01','CA02','CA03','CA04','CA05');
} finally {
  await browser.close();
  await writeFile(output+'/resultados-HU.json',JSON.stringify(results,null,2)+'\n');
}
