package io.github.whdt.dsl.builder

import io.github.whdt.core.hdt.HdtId
import io.github.whdt.dsl.WhdtDsl
import io.github.whdt.core.hdt.model.property.PropertyValue
import io.github.whdt.core.hdt.model.Model
import io.github.whdt.core.hdt.model.ModelDescription
import io.github.whdt.core.hdt.model.ModelId
import io.github.whdt.core.hdt.model.ModelName
import io.github.whdt.core.hdt.model.property.Property
import io.github.whdt.core.hdt.model.property.PropertyDescription
import io.github.whdt.core.hdt.model.property.PropertyName
import kotlin.time.Clock
import kotlin.time.Instant

@WhdtDsl
class ModelBuilder(private val hdtId: HdtId, private val modelName: ModelName) {
    private var description: ModelDescription? = null
    private val properties = mutableListOf<Property>()

    private fun modelId(): ModelId = ModelId("$hdtId:$modelName")

    fun description(text: String) {
        description = ModelDescription(text)
    }

    /**
     * Creates a "pending" property spec, then you call `.of(...)` to set the value and add it.
     */
    fun property(id: String, name: String, description: String, timestamp: Instant = Clock.System.now()): PropertySpec =
        PropertySpec(
            add = { value ->
                properties += Property(
                    modelId = modelId(),
                    name = PropertyName(name),
                    description = PropertyDescription(description),
                    timestamp = timestamp,
                    value = value
                )
            }
        )

    fun build(): Model =
        Model(
            hdtId = hdtId,
            name = modelName,
            description = description ?: ModelDescription("Model description for ${modelId()}"),
            properties = properties.toList()
        )

    class PropertySpec(private val add: (PropertyValue) -> Unit) {
        fun of(value: PropertyValue) {
            add(value)
        }

        fun of(value: String) = of(PropertyValue.StringPropertyValue(value))
        fun of(value: Int) = of(PropertyValue.IntPropertyValue(value))
        fun of(value: Float) = of(PropertyValue.FloatPropertyValue(value))
        fun of(value: Boolean) = of(PropertyValue.BooleanPropertyValue(value))
        fun of(value: Double) = of(PropertyValue.DoublePropertyValue(value))
        fun of(value: Long) = of(PropertyValue.LongPropertyValue(value))

        fun empty() = of(PropertyValue.EmptyPropertyValue)
    }
}