package lt.vgtu.konspektai.notification.entity;

import java.util.List;

import lt.vgtu.konspektai.notification.domain.NotificationView;
import lt.vgtu.konspektai.notification.domain.OutboundEmail;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Esybės ↔ domeno modeliai. */
@Mapper
public interface NotificationEntityMapper {

    @Mapping(target = "read", expression = "java(entity.getReadAt() != null)")
    NotificationView toView(NotificationEntity entity);

    List<NotificationView> toViews(List<NotificationEntity> entities);

    OutboundEmail toEmail(OutboundEmailEntity entity);

    List<OutboundEmail> toEmails(List<OutboundEmailEntity> entities);
}
