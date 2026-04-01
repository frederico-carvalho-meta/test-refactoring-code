package br.com.lojasrenner.isldevolution.facade;

import br.com.lojasrenner.isldevolution.response.ReleaseNoteResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@ConditionalOnProperty(value = "app.feignclient.enable", havingValue = "true", matchIfMissing = true)
@FeignClient(url = "${client.release-notes.service-uri}", name = "release-notes-client")
public interface ReleaseNotesClient {

    @GetMapping("${client.release-notes.base-context}/releasenotes/read/pending")
    List<ReleaseNoteResponse> getPendingNotes(
            @RequestParam("appName") String appName,
            @RequestParam(value = "menuName", required = false) String menuName,
            @RequestParam(value = "matricula", required = false) String matricula);

    @PutMapping("${client.release-notes.base-context}/releasenotes/{noteId}/read")
    ReleaseNoteResponse markAsRead(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String matricula,
            @PathVariable("noteId") Long noteId);
}
