package com.icabo.account;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@io.quarkus.Generated(value = "by gRPC proto compiler (version 1.69.1)", comments = "Source: account.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class AccountServiceGrpc {

    private AccountServiceGrpc() {
    }

    public static final java.lang.String SERVICE_NAME = "com.icabo.account.AccountService";

    // Static method descriptors that strictly reflect the proto.
    private static volatile io.grpc.MethodDescriptor<com.icabo.account.ValidateAccountRequest, com.icabo.account.ValidateAccountResponse> getValidateAccountMethod;

    @io.grpc.stub.annotations.RpcMethod(fullMethodName = SERVICE_NAME + '/' + "ValidateAccount", requestType = com.icabo.account.ValidateAccountRequest.class, responseType = com.icabo.account.ValidateAccountResponse.class, methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
    public static io.grpc.MethodDescriptor<com.icabo.account.ValidateAccountRequest, com.icabo.account.ValidateAccountResponse> getValidateAccountMethod() {
        io.grpc.MethodDescriptor<com.icabo.account.ValidateAccountRequest, com.icabo.account.ValidateAccountResponse> getValidateAccountMethod;
        if ((getValidateAccountMethod = AccountServiceGrpc.getValidateAccountMethod) == null) {
            synchronized (AccountServiceGrpc.class) {
                if ((getValidateAccountMethod = AccountServiceGrpc.getValidateAccountMethod) == null) {
                    AccountServiceGrpc.getValidateAccountMethod = getValidateAccountMethod = io.grpc.MethodDescriptor.<com.icabo.account.ValidateAccountRequest, com.icabo.account.ValidateAccountResponse>newBuilder().setType(io.grpc.MethodDescriptor.MethodType.UNARY).setFullMethodName(generateFullMethodName(SERVICE_NAME, "ValidateAccount")).setSampledToLocalTracing(true).setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(com.icabo.account.ValidateAccountRequest.getDefaultInstance())).setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(com.icabo.account.ValidateAccountResponse.getDefaultInstance())).setSchemaDescriptor(new AccountServiceMethodDescriptorSupplier("ValidateAccount")).build();
                }
            }
        }
        return getValidateAccountMethod;
    }

    /**
     * Creates a new async stub that supports all call types for the service
     */
    public static AccountServiceStub newStub(io.grpc.Channel channel) {
        io.grpc.stub.AbstractStub.StubFactory<AccountServiceStub> factory = new io.grpc.stub.AbstractStub.StubFactory<AccountServiceStub>() {

            @java.lang.Override
            public AccountServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
                return new AccountServiceStub(channel, callOptions);
            }
        };
        return AccountServiceStub.newStub(factory, channel);
    }

    /**
     * Creates a new blocking-style stub that supports unary and streaming output calls on the service
     */
    public static AccountServiceBlockingStub newBlockingStub(io.grpc.Channel channel) {
        io.grpc.stub.AbstractStub.StubFactory<AccountServiceBlockingStub> factory = new io.grpc.stub.AbstractStub.StubFactory<AccountServiceBlockingStub>() {

            @java.lang.Override
            public AccountServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
                return new AccountServiceBlockingStub(channel, callOptions);
            }
        };
        return AccountServiceBlockingStub.newStub(factory, channel);
    }

    /**
     * Creates a new ListenableFuture-style stub that supports unary calls on the service
     */
    public static AccountServiceFutureStub newFutureStub(io.grpc.Channel channel) {
        io.grpc.stub.AbstractStub.StubFactory<AccountServiceFutureStub> factory = new io.grpc.stub.AbstractStub.StubFactory<AccountServiceFutureStub>() {

            @java.lang.Override
            public AccountServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
                return new AccountServiceFutureStub(channel, callOptions);
            }
        };
        return AccountServiceFutureStub.newStub(factory, channel);
    }

    /**
     */
    public interface AsyncService {

        /**
         */
        default void validateAccount(com.icabo.account.ValidateAccountRequest request, io.grpc.stub.StreamObserver<com.icabo.account.ValidateAccountResponse> responseObserver) {
            io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getValidateAccountMethod(), responseObserver);
        }
    }

    /**
     * Base class for the server implementation of the service AccountService.
     */
    public static abstract class AccountServiceImplBase implements io.grpc.BindableService, AsyncService {

        @java.lang.Override
        public io.grpc.ServerServiceDefinition bindService() {
            return AccountServiceGrpc.bindService(this);
        }
    }

    /**
     * A stub to allow clients to do asynchronous rpc calls to service AccountService.
     */
    public static class AccountServiceStub extends io.grpc.stub.AbstractAsyncStub<AccountServiceStub> {

        private AccountServiceStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            super(channel, callOptions);
        }

        @java.lang.Override
        protected AccountServiceStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new AccountServiceStub(channel, callOptions);
        }

        /**
         */
        public void validateAccount(com.icabo.account.ValidateAccountRequest request, io.grpc.stub.StreamObserver<com.icabo.account.ValidateAccountResponse> responseObserver) {
            io.grpc.stub.ClientCalls.asyncUnaryCall(getChannel().newCall(getValidateAccountMethod(), getCallOptions()), request, responseObserver);
        }
    }

    /**
     * A stub to allow clients to do synchronous rpc calls to service AccountService.
     */
    public static class AccountServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<AccountServiceBlockingStub> {

        private AccountServiceBlockingStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            super(channel, callOptions);
        }

        @java.lang.Override
        protected AccountServiceBlockingStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new AccountServiceBlockingStub(channel, callOptions);
        }

        /**
         */
        public com.icabo.account.ValidateAccountResponse validateAccount(com.icabo.account.ValidateAccountRequest request) {
            return io.grpc.stub.ClientCalls.blockingUnaryCall(getChannel(), getValidateAccountMethod(), getCallOptions(), request);
        }
    }

    /**
     * A stub to allow clients to do ListenableFuture-style rpc calls to service AccountService.
     */
    public static class AccountServiceFutureStub extends io.grpc.stub.AbstractFutureStub<AccountServiceFutureStub> {

        private AccountServiceFutureStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            super(channel, callOptions);
        }

        @java.lang.Override
        protected AccountServiceFutureStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new AccountServiceFutureStub(channel, callOptions);
        }

        /**
         */
        public com.google.common.util.concurrent.ListenableFuture<com.icabo.account.ValidateAccountResponse> validateAccount(com.icabo.account.ValidateAccountRequest request) {
            return io.grpc.stub.ClientCalls.futureUnaryCall(getChannel().newCall(getValidateAccountMethod(), getCallOptions()), request);
        }
    }

    private static final int METHODID_VALIDATE_ACCOUNT = 0;

    private static final class MethodHandlers<Req, Resp> implements io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>, io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>, io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>, io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {

        private final AsyncService serviceImpl;

        private final int methodId;

        MethodHandlers(AsyncService serviceImpl, int methodId) {
            this.serviceImpl = serviceImpl;
            this.methodId = methodId;
        }

        @java.lang.Override
        @java.lang.SuppressWarnings("unchecked")
        public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
            switch(methodId) {
                case METHODID_VALIDATE_ACCOUNT:
                    serviceImpl.validateAccount((com.icabo.account.ValidateAccountRequest) request, (io.grpc.stub.StreamObserver<com.icabo.account.ValidateAccountResponse>) responseObserver);
                    break;
                default:
                    throw new AssertionError();
            }
        }

        @java.lang.Override
        @java.lang.SuppressWarnings("unchecked")
        public io.grpc.stub.StreamObserver<Req> invoke(io.grpc.stub.StreamObserver<Resp> responseObserver) {
            switch(methodId) {
                default:
                    throw new AssertionError();
            }
        }
    }

    public static io.grpc.ServerServiceDefinition bindService(AsyncService service) {
        return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor()).addMethod(getValidateAccountMethod(), io.grpc.stub.ServerCalls.asyncUnaryCall(new MethodHandlers<com.icabo.account.ValidateAccountRequest, com.icabo.account.ValidateAccountResponse>(service, METHODID_VALIDATE_ACCOUNT))).build();
    }

    private static abstract class AccountServiceBaseDescriptorSupplier implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {

        AccountServiceBaseDescriptorSupplier() {
        }

        @java.lang.Override
        public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
            return com.icabo.account.Account.getDescriptor();
        }

        @java.lang.Override
        public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
            return getFileDescriptor().findServiceByName("AccountService");
        }
    }

    private static final class AccountServiceFileDescriptorSupplier extends AccountServiceBaseDescriptorSupplier {

        AccountServiceFileDescriptorSupplier() {
        }
    }

    private static final class AccountServiceMethodDescriptorSupplier extends AccountServiceBaseDescriptorSupplier implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {

        private final java.lang.String methodName;

        AccountServiceMethodDescriptorSupplier(java.lang.String methodName) {
            this.methodName = methodName;
        }

        @java.lang.Override
        public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
            return getServiceDescriptor().findMethodByName(methodName);
        }
    }

    private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

    public static io.grpc.ServiceDescriptor getServiceDescriptor() {
        io.grpc.ServiceDescriptor result = serviceDescriptor;
        if (result == null) {
            synchronized (AccountServiceGrpc.class) {
                result = serviceDescriptor;
                if (result == null) {
                    serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME).setSchemaDescriptor(new AccountServiceFileDescriptorSupplier()).addMethod(getValidateAccountMethod()).build();
                }
            }
        }
        return result;
    }
}
