package com.example.CulinaryBlog.service;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Role;
import com.example.CulinaryBlog.repository.PersonRepository;
import com.example.CulinaryBlog.repository.RoleRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {
    private final PersonRepository personRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(PersonRepository personRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        Person person = personRepository.findByUsername(username);

        if (person == null)
            throw new UsernameNotFoundException("Пользователь не найден!");
        return person;
    }

    public boolean savePerson(Person person){
        Person personNew = personRepository.findByUsername(person.getUsername());

        if (personNew != null)
            return false;

        Role userRole = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Роль ROLE_USER не найдена в БД!"));
        person.setRole(userRole);

        //Хэширование паролей
        person.setPassword(passwordEncoder.encode(person.getPassword()));
        personRepository.save(person);

        return true;
    }
    public List<Person> findAll() {
        return personRepository.findAll();
    }


}