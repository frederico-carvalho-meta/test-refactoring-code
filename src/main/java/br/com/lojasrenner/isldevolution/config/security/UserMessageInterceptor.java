package br.com.lojasrenner.isldevolution.config.security;

import static java.util.Optional.ofNullable;

import java.lang.reflect.Method;
import java.util.Map;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.aop.AfterReturningAdvice;
import org.springframework.aop.MethodBeforeAdvice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class UserMessageInterceptor implements MethodBeforeAdvice, AfterReturningAdvice, MessagePostProcessor {

   @Autowired
    private ObjectMapper mapper;

    @Autowired
    private UserStore userStore;

    /**
     *
     * @param method
     * @param args
     * @param target
     * @throws Throwable
     */
    @Override
    public void before(final Method method, final Object[] args, final Object target) throws Throwable {

        final Message message = (Message) args[1];

        final String json = ofNullable(message.getMessageProperties().getHeaders().get("user"))
                .map(o -> (String) o)
                .orElseGet(() -> null);

        userStore.setCurrentUser(new UserConverter.FromJson().apply(mapper, json));

    }

    /**
     *
     * @param message
     * @return
     * @throws AmqpException
     */
    @Override
    public Message postProcessMessage(final Message message) throws AmqpException {

        final Map<String, Object> headers = message.getMessageProperties().getHeaders();

        headers.put("user", new UserConverter.ToJson().apply(mapper, userStore.getCurrentUser()));

        return message;
    }

    /**
     *
     * @param returnValue
     * @param method
     * @param args
     * @param target
     * @throws Throwable
     */
    @Override
    public void afterReturning(final Object returnValue, final Method method, final Object[] args, final Object target) throws Throwable {
        userStore.clear();
    }
}
