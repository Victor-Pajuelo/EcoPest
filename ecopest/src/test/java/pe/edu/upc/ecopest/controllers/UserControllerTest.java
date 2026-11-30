package pe.edu.upc.ecopest.controllers;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.edu.upc.ecopest.dtos.UserDTO;
import pe.edu.upc.ecopest.entities.*;
import pe.edu.upc.ecopest.servicesinterfaces.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {
    @Test
    void editingUserWithoutPasswordPreservesTheExistingPassword() {
        IUserService users = mock(IUserService.class); IRoleService roles = mock(IRoleService.class);
        IBusinessEntityService companies = mock(IBusinessEntityService.class);
        User existing = new User(); existing.setIdUser(1L); existing.setPassword("existing-hash-unchanged");
        Role role = new Role(); role.setIdRole(1L); BusinessEntity company = new BusinessEntity(); company.setIdBusinessEntity(1L);
        when(users.findById(1L)).thenReturn(Optional.of(existing));
        when(roles.findById(1L)).thenReturn(Optional.of(role));
        when(companies.findById(1L)).thenReturn(Optional.of(company));
        UserController controller = new UserController(users, roles, companies, new ModelMapper(), new BCryptPasswordEncoder());
        UserDTO dto = new UserDTO(); dto.setIdUser(1L); dto.setRoleId(1L); dto.setBusinessEntityId(1L);
        dto.setName("Nombre editado"); dto.setEmail("test@example.invalid"); dto.setPassword(""); dto.setActive(true);
        controller.update(dto);
        assertEquals("existing-hash-unchanged", existing.getPassword());
        assertEquals("Nombre editado", existing.getName()); verify(users).update(existing);
    }

    @Test
    void creatingUserStillRequiresAnEightCharacterPassword() {
        UserController controller = new UserController(mock(IUserService.class), mock(IRoleService.class),
                mock(IBusinessEntityService.class), new ModelMapper(), new BCryptPasswordEncoder());
        UserDTO dto = new UserDTO();
        assertThrows(IllegalArgumentException.class, () -> controller.register(dto));
        dto.setPassword("short");
        assertThrows(IllegalArgumentException.class, () -> controller.register(dto));
    }
}
