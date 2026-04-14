package com.gft.envio_rapido_api.repositories;

import com.gft.envio_rapido_api.models.Envio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, UUID> {
}
