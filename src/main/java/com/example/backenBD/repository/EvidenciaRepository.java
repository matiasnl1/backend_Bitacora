package com.example.backenBD.repository;
import com.example.backenBD.model.EvidenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EvidenciaRepository extends JpaRepository<EvidenciaEntity,Long> {
 List<EvidenciaEntity> findByRegistroId(Long id);
 long countByRegistroId(Long id);
}
