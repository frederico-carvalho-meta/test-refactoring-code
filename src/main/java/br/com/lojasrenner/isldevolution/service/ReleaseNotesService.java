package br.com.lojasrenner.isldevolution.service;

import br.com.lojasrenner.isldevolution.entity.ReleaseNoteView;
import br.com.lojasrenner.isldevolution.facade.ReleaseNotesClient;
import br.com.lojasrenner.isldevolution.repository.ReleaseNoteViewRepository;
import br.com.lojasrenner.isldevolution.response.ReleaseNoteResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReleaseNotesService {

    @Autowired
    private ReleaseNotesClient releaseNotesClient;

    @Value("${client.applicationName}")
    private String applicationName;

    @Value("${release-notes.display-period-months:6}")
    private Integer displayPeriodMonths;

    @Autowired
    ReleaseNoteViewRepository releaseNoteViewRepository;

    private static final String APP_NAME = "OMNI";
    private static final String MENU_NAME_DEVOLUTION = "DEVOLUCAO_RETAGUARDA";

    public List<ReleaseNoteResponse> getPendingNotesForDevolution(String matricula) {
        return getPendingNotesForMenu(MENU_NAME_DEVOLUTION, matricula);
    }

    public List<ReleaseNoteResponse> getPendingNotesForMenu(String menuName, String matricula) {
        log.debug("Buscando notas pendentes | App: {} | Menu: {} | Matrícula: {} | Período: {} meses",
                APP_NAME, menuName, matricula, displayPeriodMonths);
        try {
            List<ReleaseNoteResponse> notes = releaseNotesClient.getPendingNotes(
                    APP_NAME, menuName, matricula);

            if (notes == null || notes.isEmpty()) {
                log.info("Nenhuma nota pendente para menu {} | Matrícula: {}", menuName, matricula);
                return new ArrayList<>();
            }

            // Registrar primeira exibição e filtrar por período
            List<ReleaseNoteResponse> filteredNotes = notes.stream()
                    .filter(note -> isWithinDisplayPeriod(note, menuName, matricula))
                    .collect(Collectors.toList());

            log.info("Notas pendentes: {} total, {} dentro do período | Menu: {} | Matrícula: {}",
                    notes.size(), filteredNotes.size(), menuName, matricula);

            return filteredNotes;

        } catch (Exception e) {
            log.warn("Erro ao buscar notas pendentes | Menu: {} | Erro: {}", menuName, e.getMessage());
            return new ArrayList<>();
        }
    }

    public void markNoteAsRead(Long noteId, String matricula) {
        log.info("Marcando nota {} como lida | Matrícula: {}", noteId, matricula);
        try {
            releaseNotesClient.markAsRead(applicationName, matricula, noteId);
            log.info("Nota {} marcada como lida | Matrícula: {}", noteId, matricula);
        } catch (Exception e) {
            log.error("Erro ao marcar nota {} como lida: {}", noteId, e.getMessage(), e);
        }
    }

    private boolean isWithinDisplayPeriod(ReleaseNoteResponse note, String menuName, String matricula) {
        Optional<ReleaseNoteView> existingView = releaseNoteViewRepository
                .findByMatriculaAndMenuNameAndNoteId(matricula, menuName, note.getId());

        LocalDateTime firstDisplayDate;

        if (existingView.isPresent()) {
            firstDisplayDate = existingView.get().getFirstDisplayDate();
        } else {
            // Primeira exibição: registrar
            firstDisplayDate = LocalDateTime.now();
            ReleaseNoteView newView = ReleaseNoteView.builder()
                    .matricula(matricula)
                    .menuName(menuName)
                    .noteId(note.getId())
                    .firstDisplayDate(firstDisplayDate)
                    .build();
            releaseNoteViewRepository.save(newView);
            log.debug("Primeira exibição registrada | Nota: {} | Menu: {} | Matrícula: {}",
                    note.getId(), menuName, matricula);
        }

        LocalDateTime expirationDate = firstDisplayDate.plusMonths(displayPeriodMonths);
        return LocalDateTime.now().isBefore(expirationDate);
    }
}
