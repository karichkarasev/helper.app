package org.buterblade.thehelperapp.retrofit;

import org.buterblade.thehelperapp.model.Request;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RequestApi {
    @POST("/requests/save")
    Call<Void> save(@Body Request request);

    @GET("/requests/get-all")
    Call<List<Request>> getAll();

    @GET("/requests/client/{clientId}")
    Call<List<Request>> getByClientId(@Path("clientId") long clientId);

    @DELETE("/requests/delete/{id}")
    Call<Void> delete(@Path("id") long id);

    @PUT("/requests/edit/status/{id}")
    Call<Void> updateStatus(@Path("id") long id, @Query("status") String status);

    @PUT("/requests/response-accept")
    Call<ResponseBody> volunteerResponseAccept(@Query("volunteer_id") long volunteerId,
                                               @Query("request_id") long requestId);

    @PUT("/requests/response-abort")
    Call<ResponseBody> volunteerResponseAbort(@Query("volunteer_id") long volunteerId,
                                                @Query("request_id") long requestId);

    @PUT("/requests/response-complete")
    Call<ResponseBody> volunteerResponseComplete(@Query("volunteer_id") long volunteerId,
                                                   @Query("request_id") long requestId);

    @GET("/requests/get-status/{id}")
    Call<String> getRequestStatus(@Path("id") long requestId);
}
