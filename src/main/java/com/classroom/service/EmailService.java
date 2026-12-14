package com.classroom.service;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import org.springframework.stereotype.Service;

/**
 * Sends the password-reset code through SMTP.
 *
 * Configuration is read from, in order:
 *   1. JVM system properties such as classroom.mail.host
 *   2. Environment variables such as CLASSROOM_MAIL_HOST
 *   3. classroom-mail.properties on the classpath
 *
 * Example:
 *   classroom.mail.host=smtp.gmail.com
 *   classroom.mail.port=587
 *   classroom.mail.username=you@gmail.com
 *   classroom.mail.password=your-app-password
 *   classroom.mail.from=you@gmail.com
 *   classroom.mail.starttls=true
 */
@Service
public class EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());
    private static final String CONFIG_FILE = "classroom-mail.properties";

    public void sendPasswordResetCode(String toEmail, String code) {
        sendPasswordResetCode(toEmail, toEmail, code);
    }

    public void sendPasswordResetCode(String toEmail, String accountEmail, String code) {
        Settings settings = readSettings();
        if (isBlank(settings.host) || isBlank(settings.from)) {
            throw new IllegalStateException(
                    "Email delivery is not configured. Set classroom.mail.host and classroom.mail.from.");
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.host", settings.host);
        properties.put("mail.smtp.port", String.valueOf(settings.port));
        properties.put("mail.smtp.auth", String.valueOf(!isBlank(settings.username)));
        properties.put("mail.smtp.connectiontimeout", "15000");
        properties.put("mail.smtp.timeout", "15000");
        properties.put("mail.smtp.writetimeout", "15000");
        if (settings.starttls) {
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.starttls.required", "true");
        }
        if (settings.ssl) {
            properties.put("mail.smtp.ssl.enable", "true");
        }

        Authenticator authenticator = null;
        if (!isBlank(settings.username)) {
            authenticator = new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(settings.username, settings.password);
                }
            };
        }

        try {
            Session session = Session.getInstance(properties, authenticator);
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(settings.from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Your Classroom password reset code", "UTF-8");
            message.setText(buildBody(accountEmail, code), "UTF-8");
            Transport.send(message);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not send password-reset email to " + toEmail, e);
            throw new IllegalStateException("The reset email could not be sent.", e);
        }
    }

    private String buildBody(String accountEmail, String code) {
        return "Your Classroom password reset code is:\n\n"
                + code + "\n\n"
                + "Account: " + accountEmail + "\n\n"
                + "This code expires in 10 minutes. If you did not request a password reset, "
                + "you can ignore this email.\n";
    }

    private Settings readSettings() {
        Properties fileProperties = loadFileProperties();

        Settings settings = new Settings();
        settings.host = setting("host", "CLASSROOM_MAIL_HOST", fileProperties);
        settings.port = intSetting("port", "CLASSROOM_MAIL_PORT", fileProperties, 587);
        settings.username = setting("username", "CLASSROOM_MAIL_USERNAME", fileProperties);
        settings.password = setting("password", "CLASSROOM_MAIL_PASSWORD", fileProperties);
        settings.from = setting("from", "CLASSROOM_MAIL_FROM", fileProperties);
        settings.starttls = booleanSetting("starttls", "CLASSROOM_MAIL_STARTTLS", fileProperties, true);
        settings.ssl = booleanSetting("ssl", "CLASSROOM_MAIL_SSL", fileProperties, false);

        if (isBlank(settings.from)) {
            settings.from = settings.username;
        }
        return settings;
    }

    private Properties loadFileProperties() {
        Properties properties = new Properties();

        String configuredPath = firstNonBlank(
                System.getProperty("classroom.mail.config"),
                System.getenv("CLASSROOM_MAIL_CONFIG"));
        if (!isBlank(configuredPath)) {
            try (InputStream input = new FileInputStream(configuredPath)) {
                properties.load(input);
                return properties;
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Could not read mail config file: " + configuredPath, e);
            }
        }

        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not read " + CONFIG_FILE + " from the classpath", e);
        }
        return properties;
    }

    private String setting(String key, String environmentKey, Properties fileProperties) {
        String property = System.getProperty("classroom.mail." + key);
        if (!isBlank(property)) {
            return property.trim();
        }
        String environment = System.getenv(environmentKey);
        if (!isBlank(environment)) {
            return environment.trim();
        }
        String fileValue = fileProperties.getProperty(key);
        return fileValue == null ? null : fileValue.trim();
    }

    private int intSetting(String key, String environmentKey, Properties fileProperties, int fallback) {
        String value = setting(key, environmentKey, fileProperties);
        if (isBlank(value)) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private boolean booleanSetting(String key, String environmentKey, Properties fileProperties, boolean fallback) {
        String value = setting(key, environmentKey, fileProperties);
        if (isBlank(value)) {
            return fallback;
        }
        return Boolean.parseBoolean(value);
    }

    private String firstNonBlank(String first, String second) {
        return isBlank(first) ? second : first;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static class Settings {
        private String host;
        private int port;
        private String username;
        private String password;
        private String from;
        private boolean starttls;
        private boolean ssl;
    }
}
