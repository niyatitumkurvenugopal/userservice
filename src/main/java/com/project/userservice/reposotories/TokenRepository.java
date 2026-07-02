package com.project.userservice.reposotories;

import com.project.userservice.models.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token,Long> {
    Optional<Token> findByValueAndDeletedEquals(String value, boolean isDeleted);


    Optional<Token> findByValueAndDeletedEqualsAndExpiringAtGreaterThan(String value, boolean isDeleted, Date expiryGreaterThan);

}
