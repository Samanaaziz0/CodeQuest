package com.codequest.app.data.remote;

import com.google.gson.annotations.SerializedName;

public final class Judge0Models {
    private Judge0Models() {}

    public static class SubmissionRequest {
        @SerializedName("source_code") public String sourceCode;
        @SerializedName("language_id") public int languageId;
        @SerializedName("stdin") public String stdin;

        public SubmissionRequest(String sourceCode, int languageId, String stdin) {
            this.sourceCode = sourceCode;
            this.languageId = languageId;
            this.stdin = stdin;
        }
    }

    public static class Status {
        @SerializedName("id") public int id;
        @SerializedName("description") public String description;
    }

    public static class SubmissionResponse {
        @SerializedName("stdout") public String stdout;
        @SerializedName("stderr") public String stderr;
        @SerializedName("compile_output") public String compileOutput;
        @SerializedName("message") public String message;
        @SerializedName("time") public String time;
        @SerializedName("memory") public Integer memory;
        @SerializedName("status") public Status status;
    }
}
