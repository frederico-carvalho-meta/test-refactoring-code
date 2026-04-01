package br.com.lojasrenner.isldevolution.repository;

import br.com.lojasrenner.isldevolution.entity.ReleaseNoteView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReleaseNoteViewRepository extends JpaRepository<ReleaseNoteView, Long> {

    Optional<ReleaseNoteView> findByMatriculaAndMenuNameAndNoteId(
            String matricula, String menuName, Long noteId);
}
