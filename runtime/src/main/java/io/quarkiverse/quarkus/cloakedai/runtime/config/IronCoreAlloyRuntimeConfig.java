package io.quarkiverse.quarkus.cloakedai.runtime.config;

import java.util.Map;
import java.util.Optional;

import io.quarkus.runtime.annotations.ConfigDocMapKey;
import io.quarkus.runtime.annotations.ConfigDocSection;
import io.quarkus.runtime.annotations.ConfigGroup;
import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithDefaults;
import io.smallrye.config.WithParentName;

@ConfigRoot(phase = ConfigPhase.RUN_TIME)
@ConfigMapping(prefix = "quarkus.cloakedai")
public interface IronCoreAlloyRuntimeConfig {

    /**
     * Default model config
     */
    IronCoreAlloyConfig defaultConfig();

    /**
     * Named model config
     */
    @ConfigDocSection
    @ConfigDocMapKey("label")
    @WithParentName
    @WithDefaults
    Map<String, IronCoreAlloyConfig> namedConfig();

    @ConfigGroup
    interface IronCoreAlloyConfig {

        /**
         *
         * Set to true to generate a random key for vector embeddings.
         * Useful for testing or dev mode.
         */
        @WithDefault("false")
        Optional<Boolean> generateRandomVectorKey();

        /**
         *
         * Set to true to generate a random key for standalone.
         * Useful for testing or dev mode.
         */
        @WithDefault("false")
        Optional<Boolean> generateRandomStandaloneKey();

        /**
         *
         * Set to true to generate a random key for deterministic.
         * Useful for testing or dev mode.
         */
        @WithDefault("false")
        Optional<Boolean> generateRandomDeterministicKey();

        /**
         * 32 bytes as base secret key for encrypting vector embeddings
         */
        Optional<String> vectorSecretKey();

        /**
         * Rotation secret for vector embeddings
         */
        Optional<String> vectorInRotationSecretKey();

        /**
         * A turning parameter that adjusts privacy vs performance tradeoff.
         * Higher more accurate for similarity but weaker privacy,
         * Lower more private, less precise results
         */
        @WithDefault("7")
        Optional<Float> approximateFactor();

        /**
         * 32 bytes as base secret key for standard encryption
         */
        Optional<String> standardSecretKey();

        /**
         * 32 bytes as base secret key for deterministic encryption
         */
        Optional<String> deterministicSecretKey();

        /**
         * Rotation secret for deterministic encryption
         */
        Optional<String> deterministicInRotationSecretKey();

    }

}
