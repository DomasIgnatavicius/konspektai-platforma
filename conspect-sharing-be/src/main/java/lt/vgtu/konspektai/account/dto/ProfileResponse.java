package lt.vgtu.konspektai.account.dto;

import java.util.List;
import java.util.UUID;

public record ProfileResponse(String email, String displayName, String timezone, UUID programId, String programName,
                              String role, List<String> timezones, List<GroupItemResponse> groups) {
}
