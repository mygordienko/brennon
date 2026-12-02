package com.mygordienko.brennon.ticket.adapter.rest;

import com.mygordienko.brennon.ticket.TicketAttachmentView;

/**
 * Composes a relative ticket attachment download URL for an attachment.
 *
 * NOTE: must be kept in sync with TicketAttachmentController#download.
 * NOTE: unlike profile images the URL is not versioned, the attachment ID is stable and never reused.
 */
public class TicketAttachmentUrlResolver {
    private static final String URL_TEMPLATE = "/api/v1/tickets/%s/attachments/%s";

    public String resolve(TicketAttachmentView attachment) {
        return URL_TEMPLATE.formatted(attachment.getTicketId(), attachment.getId());
    }
}
