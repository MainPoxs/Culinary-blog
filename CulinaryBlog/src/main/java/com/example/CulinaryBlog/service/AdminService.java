package com.example.CulinaryBlog.service;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Role;
import com.example.CulinaryBlog.repository.PersonRepository;
import com.example.CulinaryBlog.repository.RoleRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AdminService {
    private final PersonRepository personRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(PersonRepository personRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public boolean savePersonWithRole(Person person, String roleName) {
        if (personRepository.findByUsername(person.getUsername()) != null) {
            return false;
        }

        Optional<Role> role = roleRepository.findByRoleName(roleName);
        if(role.isEmpty()) {
            throw new RuntimeException("Роль " + roleName + " не найдена в БД!");
        }
        person.setRole(role.get());
        person.setPassword(passwordEncoder.encode(person.getPassword()));
        personRepository.save(person);
        return true;
    }
    public Person findById(Integer id) {
        return personRepository.findById(id)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Пользователь не найден!"));
    }
    public void updatePerson(Person person) {
        personRepository.save(person);
    }

    public void deleteUser(Person p) {
        personRepository.delete(p);
    }
}
