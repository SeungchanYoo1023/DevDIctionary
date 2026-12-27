package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.Personal_entry;
import com.personal.devDictionary.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonalEntryRepository extends JpaRepository<Personal_entry,Long> {

    Optional<Personal_entry> findByUser_IdAndEntry_Id(Long userId, Long entryId);
}
