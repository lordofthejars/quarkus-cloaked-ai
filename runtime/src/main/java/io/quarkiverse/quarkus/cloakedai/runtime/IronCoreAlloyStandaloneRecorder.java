package io.quarkiverse.quarkus.cloakedai.runtime;

import java.util.function.Supplier;

import com.ironcorelabs.ironcore_alloy_java.AlloyException;
import com.ironcorelabs.ironcore_alloy_java.Standalone;

import io.quarkiverse.quarkus.cloakedai.runtime.client.StandaloneBuilder;
import io.quarkiverse.quarkus.cloakedai.runtime.config.IronCoreAlloyRuntimeConfig;
import io.quarkus.runtime.RuntimeValue;
import io.quarkus.runtime.annotations.Recorder;

@Recorder
public class IronCoreAlloyStandaloneRecorder {

    private final RuntimeValue<IronCoreAlloyRuntimeConfig> config;

    public IronCoreAlloyStandaloneRecorder(RuntimeValue<IronCoreAlloyRuntimeConfig> config) {
        this.config = config;
    }

    public Supplier<Standalone> standaloneInstance() {
        return () -> {
            try {
                return new StandaloneBuilder(config.getValue())
                        .build();
            } catch (AlloyException e) {
                throw new RuntimeException(e);
            }
        };
    }

}
