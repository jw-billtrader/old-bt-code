package com.jenrise.utils.web;

import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.lang.invoke.MethodHandles;
import java.util.Map;
import java.util.Optional;

/**
 * Created by jw on 7/11/16.
 */
public abstract class SimpleWebController<M, V, R> {  // M - Model, V - Veiw

    org.slf4j.Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public ModelAndView showForm(HttpServletRequest request) {
        logger.info(this.getClass().getSimpleName() + ":showForm() called");
        ModelAndView mav = initializeForm(request);
        return mav;
    }

    public abstract ModelAndView initializeForm(HttpServletRequest request);


    public ModelAndView createMav(String modelName, M model, String viewName) {
        ModelAndView mav = new ModelAndView(viewName);
        mav.addObject(modelName, model);
        return mav;
    }

    public ModelAndView createMav(M model, String viewName) {
        String modelName = Optional.ofNullable(viewName.split("/")[1]).orElse(viewName);
        ModelAndView mav = new ModelAndView(viewName);
        mav.addObject(modelName, model);
        return mav;
    }

    public ModelAndView createStringBasedMav(Map<String, String> modelMap, String viewName) {
        ModelAndView mav = new ModelAndView();
        modelMap.keySet().stream().forEach(key -> mav.addObject(key, modelMap.get(key)));
        mav.setViewName(viewName);
        return mav;
    }

    public ModelAndView createMav(Map<String, M> modelMap, String viewName) {
        ModelAndView mav = new ModelAndView();
        modelMap.keySet().stream().forEach(key -> mav.addObject(key, modelMap.get(key)));
        mav.setViewName(viewName);
        return mav;
    }


    protected V processForm(M model, R result, HttpServletRequest request) throws Exception {
        logger.info(this.getClass().getSimpleName() + ":processForm() called");
        return processFormDelegatorHandle(model, result, request);
    }


    public abstract V processFormDelegatorHandle(M model, R result, HttpServletRequest request) throws Exception;

}
