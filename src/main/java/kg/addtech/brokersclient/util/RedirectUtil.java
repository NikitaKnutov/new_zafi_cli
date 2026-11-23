package kg.addtech.brokersclient.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class RedirectUtil {
    public static final Logger LOGGER = LoggerFactory.getLogger(RedirectUtil.class);

    public static ModelAndView redirect(String path) {
        RedirectView view = new RedirectView();
        view.setUrl(path);
        view.setExposeModelAttributes(false);
        return new ModelAndView(view);
    }

    public static ModelAndView redirect(String path, Map<String, String> params) {
        RedirectView view = new RedirectView();
        view.setUrl(handleParams(path, params));
        view.setExposeModelAttributes(false);
        return new ModelAndView(view);
    }

    private static String handleParams(String path, Map<String, String> params) {
        if (params != null) {
            path += "?";
            StringBuilder pathBuilder = new StringBuilder(path);
            for (Map.Entry<String, String> entry : params.entrySet()) {
                pathBuilder.append(entry.getKey());
                pathBuilder.append("=");
                pathBuilder.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
                pathBuilder.append("&");
            }
            path = pathBuilder.substring(0, pathBuilder.length() - 1);
        }
        return path;
    }

}
