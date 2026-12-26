package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.User_entry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserEntryRepository extends JpaRepository<User_entry,Long>{

}
