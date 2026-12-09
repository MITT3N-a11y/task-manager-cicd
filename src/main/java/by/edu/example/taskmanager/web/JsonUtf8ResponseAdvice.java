package by.edu.example.taskmanager.web;

import java.nio.charset.StandardCharsets;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * Гарантирует UTF-8 в Content-Type для JSON-ответов.
 * Нужен, чтобы кириллица в сообщениях об ошибках корректно отображалась в клиентах.
 */
@ControllerAdvice
public class JsonUtf8ResponseAdvice implements ResponseBodyAdvice<Object> {
    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (selectedContentType != null && selectedContentType.includes(MediaType.APPLICATION_JSON)) {
            response.getHeaders().setContentType(
                    new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8));
        }
        return body;
    }
}
