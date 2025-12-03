# Minecraft Fabric 1.21.3 Enchantments Component Access Guide

## Problem
In Minecraft Fabric 1.21.3, the class `net.minecraft.component.type.EnchantmentsComponent` does **not exist**. The old API has been changed.

## Solution
Use `ItemEnchantmentsComponent` instead, which is the correct data component type in 1.21.3.

## Correct Imports
```java
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;  // NOT EnchantmentsComponent
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.entry.RegistryEntry;
```

## How to Access Enchantments from ItemStack in 1.21.3

### For Regular Enchanted Items
```java
ItemStack stack = /* your itemstack */;
ItemEnchantmentsComponent enchantments = stack.get(DataComponentTypes.ENCHANTMENTS);
if (enchantments != null && !enchantments.isEmpty()) {
    // Process enchantments
}
```

### For Enchanted Books (Special Case)
```java
ItemStack stack = /* your itemstack */;
if (stack.getItem() == Items.ENCHANTED_BOOK) {
    ItemEnchantmentsComponent storedEnchantments = stack.get(DataComponentTypes.STORED_ENCHANTMENTS);
    if (storedEnchantments != null && !storedEnchantments.isEmpty()) {
        // Process stored enchantments
    }
}
```

## Working with ItemEnchantmentsComponent

### Getting All Enchantments
```java
for (RegistryEntry<Enchantment> enchantment : enchantments.getEnchantments()) {
    // Process each enchantment
}
```

### Getting Enchantment Level
```java
ItemEnchantmentsComponent enchantments = /* ... */;
RegistryEntry<Enchantment> enchantment = /* ... */;
int level = enchantments.getLevel(enchantment);
```

### Getting Enchantment Name
```java
RegistryEntry<Enchantment> enchantment = /* ... */;
Optional<String> key = enchantment.getKey().map(k -> k.getValue().getPath());
String name = key.orElse("unknown"); // Returns like "sharpness", "protection", etc.
```

## Key Differences from Older Versions

| Aspect | 1.20.x | 1.21.3 |
|--------|--------|--------|
| Main Class | `EnchantmentsComponent` | `ItemEnchantmentsComponent` |
| Import Path | `net.minecraft.component.type.EnchantmentsComponent` | `net.minecraft.component.type.ItemEnchantmentsComponent` |
| Component Type (regular) | `DataComponentTypes.ENCHANTMENTS` | `DataComponentTypes.ENCHANTMENTS` |
| Component Type (books) | `DataComponentTypes.STORED_ENCHANTMENTS` | `DataComponentTypes.STORED_ENCHANTMENTS` |
| Method to get all | `getEnchantments()` | `getEnchantments()` |
| Method to get level | `getLevel(enchantment)` | `getLevel(enchantment)` |

## Complete Working Example

See `EnchantmentSearcher.java` in this project for a complete, working implementation that:
1. Accesses enchantments from regular items
2. Handles enchanted books specially
3. Searches enchantment names and levels
4. Uses correct 1.21.3 imports and APIs

## Version Information
- **Minecraft Version**: 1.21.3
- **Yarn Mappings**: 1.21.3+build.2-v2
- **Fabric Loader**: >=0.16.9
- **Java Version**: 21+

## Testing
Build successful with Gradle 8.11.1 and Fabric Loom 1.9.2.
