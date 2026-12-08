package org.buterblade.thehelperapp.retrofit;

import org.buterblade.thehelperapp.model.UserEntity;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface UserEntityApi {

    @GET("/users/get-all")
    Call<List<UserEntity>> getAllUsers();

    @POST("/users/login")
    Call<UserEntity> login(@Body UserEntity user);

    @FormUrlEncoded
    @POST("/users/register")
    Call<ResponseBody> registerUser(@Field("first_name") String firstName,
                                @Field("second_name") String secondName,
                                @Field("username") String username,
                                @Field("email") String email,
                                @Field("password") String password);

    @GET("/users/{email}")
    Call<UserEntity> getUser(@Path("email") String email);

    @PATCH("/users/update/{id}")
    Call<UserEntity> updateUser(@Path("id") long id, @Body UserEntity user);

    @FormUrlEncoded
    @POST("/volunteers/register")
    Call<ResponseBody> registerVolunteer(@Field("is_available") boolean isAvailable,
                                         @Field("skills") String skills,
                                         @Field("user_id") Long id,
                                         @Field("completed_tasks") int completedTasksCount);

    @GET("/volunteers/available/{id}")
    Call<Boolean> isVolunteerAvailable(@Path("id") long id);

    @GET("/volunteers/get/{id}")
    Call<Boolean> isVolunteer(@Path("id") long id);

    @GET("/volunteers/skills/{id}")
    Call<List<String>> getVolunteerSkills(@Path("id") long id);

    @GET("/volunteers/get-completed-tasks-count/{id}")
    Call<Integer> getCompletedTasksCount(@Path("id") long id);
}
