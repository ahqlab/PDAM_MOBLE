package com.wooti.tech.retrofit;


import com.wooti.tech.constraint.AppConstant;
import com.wooti.tech.retrofit.service.LoginService;
import com.wooti.tech.retrofit.service.ReportService;

import java.util.concurrent.TimeUnit;

import lombok.Getter;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Getter
public class NetRetrofit {

    private static NetRetrofit ourInstance = new NetRetrofit();

    public static NetRetrofit getInstance() {
        return ourInstance;
    }

    private NetRetrofit() {

    }

    OkHttpClient okHttpClient = new OkHttpClient().newBuilder()
            .connectTimeout(AppConstant.LIMITED_TIME, TimeUnit.SECONDS)
            .readTimeout(AppConstant.LIMITED_TIME, TimeUnit.SECONDS)
            .writeTimeout(AppConstant.LIMITED_TIME, TimeUnit.SECONDS)
            .build();


    Retrofit retrofit = new Retrofit.Builder()
            //.baseUrl("http://211.169.248.220/")
            //.baseUrl("http://www.thewoori8104.com/pdam/")
            .baseUrl("https://www.we8104.com/")
            //.baseUrl("http://www.wcc8104.com/")
            //.baseUrl("http://222.114.173.105:9312/web-template-mybatis/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // 파싱등록
            .build();

    LoginService loginService = retrofit.create(LoginService.class);

    ReportService reportService = retrofit.create(ReportService.class);

    public LoginService getLoginService() {
        return loginService;
    }

    public ReportService getReportService() {
        return reportService;
    }

}

