package com.tecnm.merida.restaurant_backend.web.config;

import com.tecnm.merida.restaurant_backend.persistence.crud.MesaCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.crud.PlatilloCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.entity.Mesa;
import com.tecnm.merida.restaurant_backend.persistence.entity.Platillo;
import com.tecnm.merida.restaurant_backend.persistence.entity.Usuario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioCrudRepository usuarioRepo;
    private final MesaCrudRepository mesaRepo;
    private final PlatilloCrudRepository platilloRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioCrudRepository usuarioRepo,
                           MesaCrudRepository mesaRepo,
                           PlatilloCrudRepository platilloRepo,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.mesaRepo = mesaRepo;
        this.platilloRepo = platilloRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() == 0) {
            Usuario admin = new Usuario();
            admin.setId("USR01");
            admin.setNombre("Brian");
            admin.setApellido("Perez");
            admin.setTelefono("9991234567");
            admin.setRol("ADMIN");
            admin.setCorreoElectronico("admin@restaurante.com");
            admin.setPassword(passwordEncoder.encode("123456"));
            usuarioRepo.save(admin);
        }

        if (mesaRepo.count() == 0) {
            Mesa m1 = new Mesa();
            m1.setNumeroMesa(1);
            m1.setCapacidad(4);
            m1.setUbicacion("Salón Principal");
            m1.setDisponible(true);
            mesaRepo.save(m1);

            Mesa m2 = new Mesa();
            m2.setNumeroMesa(2);
            m2.setCapacidad(2);
            m2.setUbicacion("Terraza");
            m2.setDisponible(true);
            mesaRepo.save(m2);
        }

        if (platilloRepo.count() == 0) {
            Platillo p1 = new Platillo();
            p1.setNombre("Tacos al Pastor (Orden 5)");
            p1.setCategoria("Plato Fuerte");
            p1.setPrecioVenta(95.00);
            p1.setDisponible(true);
            platilloRepo.save(p1);

            Platillo p2 = new Platillo();
            p2.setNombre("Agua de Horchata 1L");
            p2.setCategoria("Bebidas");
            p2.setPrecioVenta(45.00);
            p2.setDisponible(true);
            platilloRepo.save(p2);
        }
    }
}