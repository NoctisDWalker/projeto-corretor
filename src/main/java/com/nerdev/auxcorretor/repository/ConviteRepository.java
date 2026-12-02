package com.nerdev.auxcorretor.repository;

import com.nerdev.auxcorretor.model.Convite;
import com.nerdev.auxcorretor.model.enums.StatusConviteEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConviteRepository extends JpaRepository<Convite, UUID> {

    boolean existsByContaIdAndEmailAndStatusConvite(UUID contaIdEmail, String email, StatusConviteEnum statusConvite);
    Optional<Convite> findByToken(String token);

}
