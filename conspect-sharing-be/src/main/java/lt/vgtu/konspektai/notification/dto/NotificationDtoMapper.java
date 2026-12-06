package lt.vgtu.konspektai.notification.dto;

import java.util.List;

import lt.vgtu.konspektai.notification.domain.NotificationView;
import lt.vgtu.konspektai.notification.domain.OutboundEmail;

import org.mapstruct.Mapper;

/** Domeno modeliai → API atsakymai. */
@Mapper
public interface NotificationDtoMapper {

    List<NotificationResponse> toResponses(List<NotificationView> views);

    EmailResponse toResponse(OutboundEmail email);

    List<EmailResponse> toEmailResponses(List<OutboundEmail> emails);
}
