package com.icabo.account;

import io.quarkus.grpc.MutinyService;

@jakarta.annotation.Generated(value = "by Mutiny Grpc generator", comments = "Source: account.proto")
public interface AccountService extends MutinyService {

    io.smallrye.mutiny.Uni<com.icabo.account.ValidateAccountResponse> validateAccount(com.icabo.account.ValidateAccountRequest request);
}
