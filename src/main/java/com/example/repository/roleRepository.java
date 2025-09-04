package com.example.repository;

import com.example.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public interface roleRepository extends JpaRepository<Role, Long>{

    //Optional used for easily to check if the role is null or not
    //findFirstByName because the name is unique it do not dupicate the role

    Optional<Role> findFirstByName(String name);
    List<Role> findAllByNameIn(List<String> names); // select * from role where name in ('admin','user')

}
