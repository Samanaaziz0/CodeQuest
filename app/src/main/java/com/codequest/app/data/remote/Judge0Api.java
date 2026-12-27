package com.codequest.app.data.remote;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface Judge0Api {
    /** wait=true makes Judge0 return the finished result in the same HTTP response. */
    @POST("submissions")
    Call<Judge0Models.SubmissionResponse> submit(
            @Query("base64_encoded") boolean base64Encoded,
            @Query("wait") boolean wait,
            @Body Judge0Models.SubmissionRequest body);
}
