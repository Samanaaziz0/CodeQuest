package com.codequest.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.codequest.app.data.remote.ApiConfig;
import com.codequest.app.data.remote.Judge0Models;
import com.codequest.app.data.remote.RetrofitClient;
import com.codequest.app.models.Languages;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Sends code to Judge0 (never executes it on the device) and exposes the outcome. */
public class PracticeViewModel extends AndroidViewModel {

    public enum State { IDLE, LOADING, SUCCESS, COMPILE_ERROR, RUNTIME_ERROR, OFFLINE, ERROR }

    public static class Result {
        public final State state;
        public final String title;
        public final String text;
        Result(State state, String title, String text) { this.state = state; this.title = title; this.text = text; }
    }

    public final MutableLiveData<Result> result = new MutableLiveData<>(new Result(State.IDLE, "", ""));
    private Call<Judge0Models.SubmissionResponse> inFlight;

    public PracticeViewModel(@NonNull Application app) { super(app); }

    public void run(Languages.Info lang, String code) {
        if (code == null || code.trim().isEmpty()) {
            result.setValue(new Result(State.ERROR, "Nothing to run", "Write some code first."));
            return;
        }
        if (!ApiConfig.isConfigured()) {
            result.setValue(offline("Judge0 is not configured (JUDGE0_BASE_URL is empty)."));
            return;
        }
        result.setValue(new Result(State.LOADING, "Running...", ""));
        if (inFlight != null) inFlight.cancel();
        inFlight = RetrofitClient.judge0().submit(false, true, new Judge0Models.SubmissionRequest(code, lang.judgeId, ""));
        inFlight.enqueue(new Callback<Judge0Models.SubmissionResponse>() {
            @Override
            public void onResponse(@NonNull Call<Judge0Models.SubmissionResponse> call,
                                   @NonNull Response<Judge0Models.SubmissionResponse> r) {
                if (!r.isSuccessful() || r.body() == null) {
                    result.postValue(httpError(r.code()));
                    return;
                }
                result.postValue(map(r.body()));
            }

            @Override
            public void onFailure(@NonNull Call<Judge0Models.SubmissionResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) return;
                if (t instanceof IOException) {
                    result.postValue(offline("Could not reach the code-execution service (" + t.getClass().getSimpleName() + ")."));
                } else {
                    result.postValue(new Result(State.ERROR, "Unexpected error", String.valueOf(t.getMessage())));
                }
            }
        });
    }

    private static Result offline(String reason) {
        return new Result(State.OFFLINE, "Offline practice mode - code was NOT executed",
                reason + "\nYou can keep editing, but no output can be produced until the service is reachable.");
    }

    private static Result httpError(int code) {
        String msg;
        if (code == 401 || code == 403) msg = "The API key is missing or invalid. See API_SETUP.md.";
        else if (code == 429) msg = "Rate limit reached. Wait a moment and try again.";
        else msg = "The service returned HTTP " + code + ".";
        return new Result(State.ERROR, "Service error", msg);
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static Result map(Judge0Models.SubmissionResponse r) {
        int id = r.status == null ? -1 : r.status.id;
        String time = r.time == null ? "" : " (" + r.time + "s)";
        switch (id) {
            case 3: {
                String out = nz(r.stdout);
                return new Result(State.SUCCESS, "Success" + time, out.isEmpty() ? "(program finished with no output)" : out);
            }
            case 6:
                return new Result(State.COMPILE_ERROR, "Compilation error", nz(r.compileOutput));
            case 5:
                return new Result(State.ERROR, "Time limit exceeded", "Your program ran too long.");
            case 7: case 8: case 9: case 10: case 11: case 12: case 14: {
                String err = nz(r.stderr);
                if (err.isEmpty()) err = nz(r.message);
                String desc = r.status != null ? nz(r.status.description) : "Runtime error";
                return new Result(State.RUNTIME_ERROR, desc, err + (nz(r.stdout).isEmpty() ? "" : "\n--- output so far ---\n" + r.stdout));
            }
            default:
                return new Result(State.ERROR, r.status != null ? nz(r.status.description) : "Unknown status",
                        nz(r.message).isEmpty() ? "The service could not run this program." : r.message);
        }
    }

    @Override
    protected void onCleared() {
        if (inFlight != null) inFlight.cancel();
    }
}
