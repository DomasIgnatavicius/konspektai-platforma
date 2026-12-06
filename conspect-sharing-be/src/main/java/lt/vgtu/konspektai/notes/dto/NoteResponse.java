package lt.vgtu.konspektai.notes.dto;

import java.util.List;

public record NoteResponse(MaterialResponse material, String content, long revision, boolean author, String authorName,
                           List<CoAuthorResponse> coauthors) {
}
