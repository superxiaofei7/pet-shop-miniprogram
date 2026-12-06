package com.petshop.common.config;

import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;
import java.math.BigDecimal;

/**
 * 查询参数容错。
 *
 * <p>小程序端历史版本可能把 undefined/null 作为字符串传给后端，
 * 这里将 "undefined"、"null" 和空串统一视为未传，避免 Long/Integer
 * 参数转换直接抛 400。非法数字仍然会抛出转换异常。</p>
 */
@ControllerAdvice
public class WebBindingConfig {

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Long.class, new NullableLongEditor());
        binder.registerCustomEditor(Integer.class, new NullableIntegerEditor());
        binder.registerCustomEditor(BigDecimal.class, new NullableBigDecimalEditor());
    }

    private static boolean isBlankValue(String text) {
        return text == null
                || text.isBlank()
                || "undefined".equalsIgnoreCase(text)
                || "null".equalsIgnoreCase(text);
    }

    private static class NullableLongEditor extends PropertyEditorSupport {
        @Override
        public void setAsText(String text) {
            if (isBlankValue(text)) {
                setValue(null);
                return;
            }
            setValue(Long.valueOf(text.trim()));
        }
    }

    private static class NullableIntegerEditor extends PropertyEditorSupport {
        @Override
        public void setAsText(String text) {
            if (isBlankValue(text)) {
                setValue(null);
                return;
            }
            setValue(Integer.valueOf(text.trim()));
        }
    }

    private static class NullableBigDecimalEditor extends PropertyEditorSupport {
        @Override
        public void setAsText(String text) {
            if (isBlankValue(text)) {
                setValue(null);
                return;
            }
            setValue(new BigDecimal(text.trim()));
        }
    }
}
