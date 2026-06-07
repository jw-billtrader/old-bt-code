package com.jenrise.utils.web

import org.slf4j.LoggerFactory
import org.springframework.web.servlet.ModelAndView

import javax.servlet.http.HttpServletRequest
import java.lang.invoke.MethodHandles
import java.util.Optional

/**
 * Created by jw on 7/11/16.
 */
abstract class SimpleWebController<M, V, R> {  // M - Model, V - Veiw

    internal var logger: org.slf4j.Logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())

    open fun showForm(request: HttpServletRequest): ModelAndView? {
        logger.info(this.javaClass.simpleName + ":showForm() called")
        return initializeForm(request)
    }

    abstract fun initializeForm(request: HttpServletRequest): ModelAndView?


    fun createMav(modelName: String, model: M?, viewName: String): ModelAndView {
        val mav = ModelAndView(viewName)
        mav.addObject(modelName, model)
        return mav
    }

    fun createMav(model: M, viewName: String): ModelAndView {
        val modelName = Optional.ofNullable(viewName.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1]).orElse(viewName)
        val mav = ModelAndView(viewName)
        mav.addObject(modelName, model)
        return mav
    }

    fun createStringBasedMav(modelMap: Map<String, String>, viewName: String): ModelAndView {
        val mav = ModelAndView()
        modelMap.keys.stream().forEach { key -> mav.addObject(key, modelMap[key]) }
        mav.setViewName(viewName)
        return mav
    }

    fun createMav(modelMap: Map<String, M>, viewName: String): ModelAndView {
        val mav = ModelAndView()
        modelMap.keys.stream().forEach { key -> mav.addObject(key, modelMap[key]) }
        mav.setViewName(viewName)
        return mav
    }


    @Throws(Exception::class)
    protected open fun processForm(model: M, result: R, request: HttpServletRequest): V? {
        logger.info(this.javaClass.simpleName + ":processForm() called")
        return processFormDelegatorHandle(model, result, request)
    }


    @Throws(Exception::class)
    abstract fun processFormDelegatorHandle(model: M, result: R, request: HttpServletRequest): V?

}
