package com.example.icaro.demo.test.extinguisher.application.port.in;

import java.time.Instant;

public interface InvitationUseCases {
    InvitationResult create(InvitationCommand command);
    AcceptInvitationResult accept(AcceptInvitationCommand command);

    record InvitationCommand(String username) {}
    record AcceptInvitationCommand(String invitationCode, String password) {}
    record InvitationResult(String invitationCode, String username, Instant expiresAt) {}
    record AcceptInvitationResult(String username) {}
}
