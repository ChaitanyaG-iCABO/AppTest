package com.icabo.account;

import java.util.function.BiFunction;
import io.quarkus.grpc.MutinyClient;

@jakarta.annotation.Generated(value = "by Mutiny Grpc generator", comments = "Source: account.proto")
public class AccountServiceClient implements AccountService, MutinyClient<MutinyAccountServiceGrpc.MutinyAccountServiceStub> {

    private final MutinyAccountServiceGrpc.MutinyAccountServiceStub stub;

    public AccountServiceClient(String name, io.grpc.Channel channel, BiFunction<String, MutinyAccountServiceGrpc.MutinyAccountServiceStub, MutinyAccountServiceGrpc.MutinyAccountServiceStub> stubConfigurator) {
        this.stub = stubConfigurator.apply(name, MutinyAccountServiceGrpc.newMutinyStub(channel));
    }

    private AccountServiceClient(MutinyAccountServiceGrpc.MutinyAccountServiceStub stub) {
        this.stub = stub;
    }

    public AccountServiceClient newInstanceWithStub(MutinyAccountServiceGrpc.MutinyAccountServiceStub stub) {
        return new AccountServiceClient(stub);
    }

    @Override
    public MutinyAccountServiceGrpc.MutinyAccountServiceStub getStub() {
        return stub;
    }

    @Override
    public io.smallrye.mutiny.Uni<com.icabo.account.ValidateAccountResponse> validateAccount(com.icabo.account.ValidateAccountRequest request) {
        return stub.validateAccount(request);
    }
}
