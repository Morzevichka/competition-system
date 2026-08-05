package ru.morzevichka.competition_system.cache;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@RequiredArgsConstructor
public class CacheAspect {

    private final ExpressionParser expressionParser;

    @Around("@annotation(cached)")
    public Object around(ProceedingJoinPoint pjp, Cached cached) throws Throwable {
        MethodSignature methodSignature = (MethodSignature) pjp.getSignature();

        Object[] args = pjp.getArgs();
        String[] parameters = methodSignature.getParameterNames();

        System.out.println("Args: " + Arrays.toString(args));
        System.out.println(Arrays.toString(parameters));

        Expression expression = expressionParser.parseExpression(cached.key());

        StandardEvaluationContext context = new StandardEvaluationContext();

        for (int i = 0; i < parameters.length; i++) {
            context.setVariable(parameters[i], args[i]);
        }

        System.out.println(cached.cache() + ":" + expression.getValue(context));

        return pjp.proceed();
    }
}
