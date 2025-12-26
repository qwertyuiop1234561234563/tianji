package com.tianji.promotion.utils;

import com.tianji.common.exceptions.BizIllegalException;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import static com.tianji.promotion.utils.MyLockType.RE_ENTRANT_LOCK;


@Aspect
@RequiredArgsConstructor
@Component
public class MyLockAspect implements Ordered {

    private final MyLockFactory lockFactory;

    @Pointcut("@annotation(MyLock)")
    public void pointcut() {}


    @Around("pointcut()")
    public Object tryLock(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature)pjp.getSignature();
        MyLock myLock = signature.getMethod().getAnnotation(MyLock.class);
        RLock lock = null;
        if (myLock != null) {
            lock = lockFactory.getLock(myLock.lockType(), myLock.name());
        }else {
            throw new BizIllegalException("请在方法上添加MyLock注解");
        }
        boolean isLock = myLock.lockStrategy().tryLock(lock, myLock);
        if(!isLock) {
            return null;
        }
        try {
            return pjp.proceed();
        }
        finally {
            lock.unlock();
        }
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
