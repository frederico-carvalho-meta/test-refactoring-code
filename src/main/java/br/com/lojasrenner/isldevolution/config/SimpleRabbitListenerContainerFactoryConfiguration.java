package br.com.lojasrenner.isldevolution.config;


import br.com.lojasrenner.isldevolution.config.security.UserMessageInterceptor;
import br.com.lojasrenner.isldevolution.inteceptor.HeaderMessageInterceptor;
import org.aopalliance.aop.Advice;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.util.List;

import static java.util.Arrays.stream;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.toList;

@Configuration
public class SimpleRabbitListenerContainerFactoryConfiguration {

    @Autowired
    private Jackson2JsonMessageConverter jackson2JsonMessageConverter;

    @Autowired
    private SimpleRabbitListenerContainerFactory listenerFactory;

    @Autowired
    private HeaderMessageInterceptor headerMessageInterceptor;

    @Autowired
    private UserMessageInterceptor userMessageInterceptor;

    @PostConstruct
    void simpleRabbitListenerContainerFactorySetup() {

        final Advice[] advices = ofNullable(listenerFactory.getAdviceChain()).orElse(new Advice[0]);

        final List<Advice> chain = stream(advices).collect(toList());
        chain.add(headerMessageInterceptor);
        chain.add(userMessageInterceptor);

        listenerFactory.setMessageConverter(jackson2JsonMessageConverter);
        listenerFactory.setAdviceChain(chain.toArray(new Advice[0]));
    }

}