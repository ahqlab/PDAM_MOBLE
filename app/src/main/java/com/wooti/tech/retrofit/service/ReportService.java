package com.wooti.tech.retrofit.service;

import com.wooti.tech.domain.CommonListResponse;
import com.wooti.tech.domain.CommonResponse;
import com.wooti.tech.domain.Device;
import com.wooti.tech.domain.Report;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ReportService {

    @POST("mobile/regist/report4")
    Call<CommonResponse<Boolean>> sendReport(@Body Report report);

    @POST("mobile/regist/report5")
    Call<CommonResponse<Boolean>> sendReport2(@Body List<Report> report);
}
