package io.quarkiverse.quarkus.cloakedai.deployment;

import com.ironcorelabs.ironcore_alloy_java.Standalone;
import io.quarkiverse.quarkus.cloakedai.runtime.IronCoreAlloyStandaloneRecorder;
import io.quarkus.arc.deployment.SyntheticBeanBuildItem;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.annotations.ExecutionTime;
import io.quarkus.deployment.annotations.Record;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.jandex.DotName;

class CloakedaiProcessor {

    private static final String FEATURE = "cloakedai";
    private static final DotName STANDALONE = DotName.createSimple(Standalone.class);
    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    @Record(ExecutionTime.RUNTIME_INIT)
    void generateStandaloneBeans(IronCoreAlloyStandaloneRecorder recorder, BuildProducer<SyntheticBeanBuildItem> beanProducer) {
        beanProducer.produce(
                SyntheticBeanBuildItem
                        .configure(STANDALONE)
                        .setRuntimeInit()
                        .defaultBean()
                        .scope(ApplicationScoped.class)
                        .supplier(recorder.standaloneInstance())
                        .done());
    }
}
