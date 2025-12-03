package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Practice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface PracticeRepository extends JpaRepository<Practice, Integer> {
    Optional<Practice> findByNum(String num);

}
