package com.trazza.trazzawebservice.matchmaking.domain.model.commands;

import java.util.UUID;

public record MarkMessagesReadCommand(Long userId, UUID matchProposalId) {
}
