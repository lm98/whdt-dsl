package io.github.whdt.dsl.builder

import io.github.whdt.core.hdt.HdtId
import io.github.whdt.core.hdt.HumanDigitalTwin
import io.github.whdt.core.hdt.interfaces.digital.DigitalInterface
import io.github.whdt.core.hdt.interfaces.digital.DigitalInterfaceName
import io.github.whdt.core.hdt.interfaces.physical.PhysicalInterface
import io.github.whdt.core.hdt.interfaces.physical.PhysicalInterfaceName
import io.github.whdt.core.hdt.model.Model
import io.github.whdt.core.hdt.model.ModelName
import io.github.whdt.core.hdt.storage.Storage
import io.github.whdt.core.hdt.storage.StorageId
import io.github.whdt.core.hdt.storage.StorageName
import io.github.whdt.core.hdt.storage.StorageType
import io.github.whdt.dsl.WhdtDsl

@WhdtDsl
class HumanDigitalTwinBuilder(private val hdtId: HdtId) {
    private val models = mutableListOf<Model>()
    private val digitalInterfaces = mutableListOf<DigitalInterface>()
    private val physicalInterfaces = mutableListOf<PhysicalInterface>()
    private val storages = mutableListOf<Storage>()

    fun model(nameRaw: String, block: ModelBuilder.() -> Unit) {
        models += ModelBuilder(hdtId, ModelName(nameRaw)).apply(block).build()
    }

    fun digitalInterface(
        nameRaw: String,
        block: DigitalInterfaceBuilder.() -> Unit
    ) {
        digitalInterfaces += DigitalInterfaceBuilder(hdtId, DigitalInterfaceName(nameRaw)).apply(block).build()
    }

    fun physicalInterface(
        nameRaw: String,
        block: PhysicalInterfaceBuilder.() -> Unit
    ) {
        physicalInterfaces += PhysicalInterfaceBuilder(hdtId, PhysicalInterfaceName(nameRaw)).apply(block).build()
    }

    fun storage(
        nameRaw: String,
        type: StorageType,
        block: StorageBuilder.() -> Unit = {}
    ) {
        storages += StorageBuilder(hdtId, StorageName(nameRaw), type).apply(block).build()
    }

    fun build(): HumanDigitalTwin =
        HumanDigitalTwin(
            hdtId = hdtId,
            models = models.toList(),
            digitalInterfaces = digitalInterfaces.toList(),
            physicalInterfaces = physicalInterfaces.toList(),
            storages = if (storages.isEmpty()) listOf(Storage.default(hdtId)) else storages.toList()
        )
}