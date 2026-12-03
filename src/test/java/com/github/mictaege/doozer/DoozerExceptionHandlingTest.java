package com.github.mictaege.doozer;

import com.github.mictaege.lenientfun.FunctionalRuntimeException;
import org.junit.jupiter.api.Test;

import static com.github.mictaege.doozer.Doozer.makeA;
import static com.github.mictaege.doozer.FaultyPerson.Fields.nickName;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DoozerExceptionHandlingTest {

    @Test
    public void shouldHandleExceptionsDuringObjectCreation() {
        assertThrows(FunctionalRuntimeException.class, () -> makeA(FaultyPerson::new));
    }

    @Test
    public void shouldHandleExceptionsDuringObjectModificationn() {
        assertThrows(FunctionalRuntimeException.class, () -> makeA(() -> new FaultyPerson("Sarah", "Klein"),
                p -> p.apply(FaultyPerson::setNickName, "Sa")));
    }

    @Test
    public void shouldHandleExceptionsIfFieldIsMissing() {
        assertThrows(FunctionalRuntimeException.class, () -> makeA(() -> new FaultyPerson("Sarah", "Klein"),
                p -> p.with(nickName, "Sa")));
    }

}