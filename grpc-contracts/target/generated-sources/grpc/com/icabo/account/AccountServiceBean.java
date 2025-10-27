package com.icabo.account;

import io.grpc.BindableService;
import io.quarkus.grpc.GrpcService;
import io.quarkus.grpc.MutinyBean;

@jakarta.annotation.Generated(value = "by Mutiny Grpc generator", comments = "Source: account.proto")
public class AccountServiceBean extends MutinyAccountServiceGrpc.AccountServiceImplBase implements BindableService, MutinyBean {

    private final AccountService delegate;

    AccountServiceBean(@GrpcService AccountService delegate) {
        this.delegate = delegate;
    }

    @Override
    public io.smallrye.mutiny.Uni<com.icabo.account.ValidateAccountResponse> validateAccount(com.icabo.account.ValidateAccountRequest request) {
        try {
            return delegate.validateAccount(request);
        } catch (UnsupportedOperationException e) {
            throw new io.grpc.StatusRuntimeException(io.grpc.Status.UNIMPLEMENTED);
        }
    }
}
