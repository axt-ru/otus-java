package ru.otus.helpers;

import freemarker.template.Configuration;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

public class TemplateProcessor {

    private final Configuration configuration;

    public TemplateProcessor(String templatesDir) {
        configuration = new Configuration(Configuration.VERSION_2_3_34);
        configuration.setClassForTemplateLoading(this.getClass(), templatesDir);
        configuration.setDefaultEncoding("UTF-8");
        configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        configuration.setLogTemplateExceptions(false);
        configuration.setWrapUncheckedExceptions(true);
    }

    public String getPage(String templateName, Map<String, Object> data) throws IOException {
        try (var stringWriter = new StringWriter()) {
            var template = configuration.getTemplate(templateName);
            template.process(data, stringWriter);
            return stringWriter.toString();
        } catch (TemplateException ex) {
            throw new IOException("Ошибка обработки шаблона: " + templateName, ex);
        }
    }
}
