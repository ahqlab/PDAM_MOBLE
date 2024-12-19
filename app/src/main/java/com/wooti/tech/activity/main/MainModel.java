package com.wooti.tech.activity.main;


import android.util.Log;

import com.wooti.tech.domain.CommonListResponse;
import com.wooti.tech.domain.CommonResponse;
import com.wooti.tech.domain.Device;
import com.wooti.tech.model.common.CommonModel;
import com.wooti.tech.retrofit.NetRetrofit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MainModel extends CommonModel {


    public void doLogin(Device domain , final DomainCallBackListner<CommonResponse<Device>> domainCallBackListner) {
        Call<CommonResponse<Device>> call = NetRetrofit.getInstance().getLoginService().doLogin(domain);
        call.enqueue(new Callback<CommonResponse<Device>>() {
            @Override
            public void onResponse(Call<CommonResponse<Device>> call, Response<CommonResponse<Device>> response) {
                if(response.code() == 200){
                    domainCallBackListner.doPostExecute(response.body());
                }else{
                    domainCallBackListner.doCancelled();
                }
                Log.e("ERROR CHATH", "code : " + response.code());

            }

            @Override
            public void onFailure(Call<CommonResponse<Device>> call, Throwable t) {
                domainCallBackListner.doCancelled();
            }
        });
    }

    public void getAllDeivceList(final DomainCallBackListner<CommonListResponse<Device>> domainCallBackListner) {
        Call<CommonListResponse<Device>> call = NetRetrofit.getInstance().getLoginService().getDeviceAllList();
        call.enqueue(new Callback<CommonListResponse<Device>>() {
            @Override
            public void onResponse(Call<CommonListResponse<Device>> call, Response<CommonListResponse<Device>> response) {
                Log.e("ERROR CHATH", "code : " + response.code());
                if(response.code() == 200){
                    domainCallBackListner.doPostExecute(response.body());
                }else{
                    domainCallBackListner.doCancelled();
                }

            }

            @Override
            public void onFailure(Call<CommonListResponse<Device>> call, Throwable t) {
                domainCallBackListner.doCancelled();
            }
        });
    }
}
