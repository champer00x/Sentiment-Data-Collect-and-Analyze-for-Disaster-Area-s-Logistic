package com.project.preprocessing;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.Gson; // <-- Import Gson

public class ApiPreprocessorAdapter implements IPreprocessor {
	private final HttpClient client;
	private final String apiUrl;
	private final Gson gson; // <-- Khai báo một đối tượng Gson

	public ApiPreprocessorAdapter(String url) {
		this.apiUrl = url;
		this.gson = new Gson(); // <-- Khởi tạo Gson
		this.client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
				.connectTimeout(Duration.ofSeconds(10)).build();
	}

	@Override
	public String process(String rawText) {
		try {
			// Tạo đối tượng Java Request
			ApiRequest requestBody = new ApiRequest(rawText);

			// Dùng Gson để biến đối tượng Java thành chuỗi JSON
			String jsonPayload = gson.toJson(requestBody);

			// Tạo và gửi Request
			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(this.apiUrl))
					.header("Content-Type", "application/json").header("Accept", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(jsonPayload)).build();

			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

			// Kiểm tra lỗi
			if (response.statusCode() != 200) {
				System.err.println("API Server lỗi: " + response.statusCode());
				return rawText;
			}

			// DÙNG GSON ĐỂ BIẾN JSON THÀNH ĐỐI TƯỢNG JAVA
			ApiResponse apiResponse = gson.fromJson(response.body(), ApiResponse.class);

			// Trả về kết quả
			return apiResponse.cleaned_text;

		} catch (Exception e) {
			System.err.println("Lỗi khi gọi API: " + e.getMessage());
			return rawText; // Trả về text gốc nếu lỗi
		}
	}
}