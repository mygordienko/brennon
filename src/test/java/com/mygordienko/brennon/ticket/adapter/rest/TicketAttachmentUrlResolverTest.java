package com.mygordienko.brennon.ticket.adapter.rest;

import java.time.OffsetDateTime;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.mygordienko.brennon.core.auth.BrennonUserId;
import com.mygordienko.brennon.ticket.TicketAttachmentId;
import com.mygordienko.brennon.ticket.TicketAttachmentView;
import com.mygordienko.brennon.ticket.TicketId;
import com.mygordienko.brennon.ticket.TicketReplyId;

public class TicketAttachmentUrlResolverTest {

    private final TicketAttachmentUrlResolver resolver = new TicketAttachmentUrlResolver();
    private final TicketId ticketId = TicketId.of(42L);
    private final TicketAttachmentId attachmentId = TicketAttachmentId.of(7);
    private final BrennonUserId authorId = BrennonUserId.of("2");
    private final OffsetDateTime created = OffsetDateTime.parse("2026-08-30T15:30:00+02:00");

    @Test
    @DisplayName("Composes relative ticket attachment download URL")
    public void givenTicketAttachment_whenUrlResolved_thenRelativeDownloadUrlReturned() {
        var attachment = new TicketAttachmentView(attachmentId, ticketId, authorId, TicketReplyId.of(3), "screenshot.png", created,
                new TicketAttachmentView.UserRelation(true));

        Assertions.assertThat(resolver.resolve(attachment))
            .isEqualTo("/api/v1/tickets/42/attachments/7");
    }
}
