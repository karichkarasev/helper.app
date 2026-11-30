package org.buterblade.thehelperapp.retrofit;

import org.buterblade.thehelperapp.model.UserEntity;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface UserEntityApi {

    @GET("/users/get-all")
    Call<List<UserEntity>> getAllUsers();

    @POST("/users/login")
    Call<UserEntity> login(@Body UserEntity user);

    @FormUrlEncoded
    @POST("/users/register")
    Call<ResponseBody> register(@Field("full_name") String fullName,
                                @Field("email") String email,
                                @Field("password") String password);
}
