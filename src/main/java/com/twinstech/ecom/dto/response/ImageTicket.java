package com.twinstech.ecom.dto.response;

import java.util.UUID;

public record ImageTicket(UUID id, String uploadUrl, String imageKey) {}
