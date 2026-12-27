package com.codequest.app.data.remote;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {
    private RetrofitClient() {}

    private static volatile Judge0Api api;

    public static Judge0Api judge0() {
        if (api == null) {
            synchronized (RetrofitClient.class) {
                if (api == null) {
                    OkHttpClient client = new OkHttpClient.Builder()
                            .connectTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                            .readTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                            .writeTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                            .addInterceptor(chain -> {
                                Request.Builder b = chain.request().newBuilder();
                                if (!ApiConfig.API_KEY.isEmpty()) {
                                    b.header(ApiConfig.KEY_HEADER, ApiConfig.API_KEY);
                                    if (!ApiConfig.HOST.isEmpty()) b.header(ApiConfig.HOST_HEADER, ApiConfig.HOST);
                                }
                                return chain.proceed(b.build());
                            })
                            .build();
                    api = new Retrofit.Builder()
                            .baseUrl(ApiConfig.BASE_URL)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(Judge0Api.class);
                }
            }
        }
        return api;
    }
}
