# 환율 계산기 #
실시간 환율 API를 활용하여 수취 국가별 달러 환율을 조회할 수 있는 계산기입니다.

## 동작 ##
_송금 국가는 USD로 고정_
+ 수취 국가는 한국/일본/필리핀 중 택 1
  + 국가 선택 시 해당 국가의 환율 및 조회 시간 표기
+ 수취금 입력
  + 0 ~ 10,000USD까지 입력 가능
  + 0원 혹은 초과 금액 입력 시 안내 팝업 표출
+ 완료 버튼 클릭 시 수취금 확인 가능


## 동작 화면 ##

![Adobe Express - currency](https://github.com/user-attachments/assets/037697b7-8f46-4a5f-8b78-1c8d840c12c9)

## 구현 ##

- [currencylayer의 API](https://currencylayer.com/)를 활용해 환율 정보를 조회합니다.
  - OkHttp를 활용하여 json 데이터를 받아온 뒤 gson으로 파싱했습니다.
    ```
    client.newCall(request).enqueue(object : Callback {
          override fun onResponse(call: Call, response: Response) {
              val body = response.body?.string()
              val result = gson.fromJson(body, CurrencyResponse::class.java)
              callback(result)
          }
        })
    ```
  - api요청은 비동기로 수행되며, 응답 수신 후 runOnUiThread를 통해 UI에 구현했습니다.
    ```
      private fun fetchData(){
        currencyTask.getLiveRates(API_KEY){ response ->
            runOnUiThread {
                if(response != null){
                    timestamp = response.timestamp
                    val time = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(timestamp * 1000)
                    binding.tvDate.text = "조회시간 : $time"
  
                    exchange_rate = response.quotes["USD$country"] ?: 0.0
                    val rateFormat = DecimalFormat("#,##0.00").format(exchange_rate)
                    binding.tvGetExchange.text = "$rateFormat $country/USD"
                }
            }
        }
    }
    ```
    
- ViewBinding을 적용하여 findViewById 사용을 제거하고 코드의 안정성과 가독성을 높였습니다.
  ```
  //Gradle.kts
  android{
    buildFeatures {
        viewBinding = true
    }
  ```
- 수취 국가 선택은 스피너를 사용했습니다.
  ```
    binding.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when(position){
                    0 -> country = "KRW"
                    1 -> country = "JPY"
                    2 -> country = "PHP"
                }
            }
  }
    ```

 - 에러 팝업 표출 시 다이얼로그에 흔들림(Shake) 애니메이션을 적용하여 오류 상태를 시각적으로 강조했습니다.
   ```
   //ErrorDialog.kt
   binding.errorDialog.startAnimation(AnimationUtils.loadAnimation(context, R.anim.shake))
   ```
   ```
   /res/anim/cycle.xml
   <cycleInterpolator
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:cycles ="3"
    />
   ```
   ```
   /res/anim/shake.xml
   <translate
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:fromXDelta="0"
    android:toXDelta="10"
    android:duration="500"
    android:interpolator="@anim/cycle"
    >
    </translate>
    ```
 - API 오류나 네트워크 연결 실패 시 오류 팝업을 띄우고 1.5초 후 앱을 종료하도록 예외 처리를 했습니다.
   ```
   val errorCode = response.error?.get("code") as Double
                        showErrorDialog(errorCode)
                        shutDown()
   ```
   ![ezgif-55a80f666d38cf8b](https://github.com/user-attachments/assets/543434a5-77f7-4d1f-b66a-dbf07368bba8)
   

   ### 아쉬운 점 및 개선 사항 ###
   - 송금 국가, 수취 국가, 송금 금액을한 번에 전달할 수 있는 API 엔드 포인트가 존재했으나\
   해당 API는 송금 금액이 0보다 큰 경우에만 호출이 가능합니다.
   ```
   http://api.currencylayer.com/convert?access_key=YOUR_ACCESS_KEY&from=USD&to=EUR&amount=25&format=1
   ``` 
   >하여 과제 요구사항에 따라 _수취 국가 선택 시 즉시 환율 정보를 제공_ 할 수 있도록 송금 금액 입력 이전 단계에서도 사용 가능한 환율 조회용 API를 활용하여 구현했습니다.
   
   - 현재는 OkHttp의 콜백 기반 비동기 처리 방식을 사용했지만, 추후 코루틴을 적용하여 비동기 로직을 보다 명확하게 분리하고 가독성과 유지보수성을 개선해보고자 합니다.
   
