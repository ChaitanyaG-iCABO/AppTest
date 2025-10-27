package com.icabo.account;

import static com.icabo.account.AccountServiceGrpc.getServiceDescriptor;
import static io.grpc.stub.ServerCalls.asyncUnaryCall;
import static io.grpc.stub.ServerCalls.asyncServerStreamingCall;
import static io.grpc.stub.ServerCalls.asyncClientStreamingCall;
import static io.grpc.stub.ServerCalls.asyncBidiStreamingCall;

@jakarta.annotation.Generated(value = "by Mutiny Grpc generator", comments = "Source: account.proto")
public final class MutinyAccountServiceGrpc implements io.quarkus.grpc.MutinyGrpc {

    private MutinyAccountServiceGrpc() {
    }

    public static MutinyAccountServiceStub newMutinyStub(io.grpc.Channel channel) {
        return new MutinyAccountServiceStub(channel);
    }

    public static class MutinyAccountServiceStub extends io.grpc.stub.AbstractStub<MutinyAccountServiceStub> implements io.quarkus.grpc.MutinyStub {

        private AccountServiceGrpc.AccountServiceStub delegateStub;

        private MutinyAccountServiceStub(io.grpc.Channel channel) {
            super(channel);
            delegateStub = AccountServiceGrpc.newStub(channel);
        }

        private MutinyAccountServiceStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            super(channel, callOptions);
            delegateStub = AccountServiceGrpc.newStub(channel).build(channel, callOptions);
        }

        @Override
        protected MutinyAccountServiceStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new MutinyAccountServiceStub(channel, callOptions);
        }

        public io.smallrye.mutiny.Uni<com.icabo.account.ValidateAccountResponse> validateAccount(com.icabo.account.ValidateAccountRequest request) {
            return io.quarkus.grpc.stubs.ClientCalls.oneToOne(request, delegateStub::validateAccount);
        }
    }

    public static abstract class AccountServiceImplBase implements io.grpc.BindableService {

        private String compression;

        /**
         * Set whether the server will try to use a compressed response.
         *
         * @param compression the compression, e.g {@code gzip}
         */
        public AccountServiceImplBase withCompression(String compression) {
            this.compression = compression;
            return this;
        }

        public io.smallrye.mutiny.Uni<com.icabo.account.ValidateAccountResponse> validateAccount(com.icabo.account.ValidateAccountRequest request) {
            throw new io.grpc.StatusRuntimeException(io.grpc.Status.UNIMPLEMENTED);
        }

        @java.lang.Override
        public io.grpc.ServerServiceDefinition bindService() {
            return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor()).addMethod(com.icabo.account.AccountServiceGrpc.getValidateAccountMethod(), asyncUnaryCall(new MethodHandlers<com.icabo.account.ValidateAccountRequest, com.icabo.account.ValidateAccountResponse>(this, METHODID_VALIDATE_ACCOUNT, compression))).build();
        }
    }

    private static final int METHODID_VALIDATE_ACCOUNT = 0;

    private static final class MethodHandlers<Req, Resp> implements io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>, io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>, io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>, io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {

        private final AccountServiceImplBase serviceImpl;

        private final int methodId;

        private final String compression;

        MethodHandlers(AccountServiceImplBase serviceImpl, int methodId, String compression) {
            this.serviceImpl = serviceImpl;
            this.methodId = methodId;
            this.compression = compression;
        }

        @java.lang.Override
        @java.lang.SuppressWarnings("unchecked")
        public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
            switch(methodId) {
                case METHODID_VALIDATE_ACCOUNT:
                    io.quarkus.grpc.stubs.ServerCalls.oneToOne((com.icabo.account.ValidateAccountRequest) request, (io.grpc.stub.StreamObserver<com.icabo.account.ValidateAccountResponse>) responseObserver, compression, serviceImpl::validateAccount);
                    break;
                default:
                    throw new java.lang.AssertionError();
            }
        }

        @java.lang.Override
        @java.lang.SuppressWarnings("unchecked")
        public io.grpc.stub.StreamObserver<Req> invoke(io.grpc.stub.StreamObserver<Resp> responseObserver) {
            switch(methodId) {
                default:
                    throw new java.lang.AssertionError();
            }
        }
    }
}
