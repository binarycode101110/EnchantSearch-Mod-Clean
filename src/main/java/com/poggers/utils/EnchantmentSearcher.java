package com.poggers.utils;

import java.util.Optional;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;

public class EnchantmentSearcher {

    /**
     * Searches for enchantments in an ItemStack that match the search query.
     * Handles enchanted books specially by checking their stored enchantments.
     * 
     * @param stack The ItemStack to search
     * @param query The search query (e.g., "sharpness 3")
     * @return true if the item matches the query
     */
    public static boolean matchesEnchantmentSearch(ItemStack stack, String query) {
        try {
            String lowerQuery = query.toLowerCase();
            
            // Check if this is an enchanted book
            if (stack.getItem() == Items.ENCHANTED_BOOK) {
                try {
                    ItemEnchantmentsComponent storedEnchantments = stack.getComponents().get(DataComponentTypes.STORED_ENCHANTMENTS);
                    if (storedEnchantments != null && !storedEnchantments.isEmpty()) {
                        return checkEnchantmentsMatch(storedEnchantments, lowerQuery);
                    }
                } catch (Throwable e) {
                    // Fallback: try using direct get
                    try {
                        Object component = stack.get(DataComponentTypes.STORED_ENCHANTMENTS);
                        if (component instanceof ItemEnchantmentsComponent) {
                            ItemEnchantmentsComponent storedEnchantments = (ItemEnchantmentsComponent) component;
                            if (!storedEnchantments.isEmpty()) {
                                return checkEnchantmentsMatch(storedEnchantments, lowerQuery);
                            }
                        }
                    } catch (Throwable ignored) {
                        // Skip if both methods fail
                    }
                }
            } else {
                // For other items, check regular enchantments
                try {
                    ItemEnchantmentsComponent enchantments = stack.getComponents().get(DataComponentTypes.ENCHANTMENTS);
                    if (enchantments != null && !enchantments.isEmpty()) {
                        return checkEnchantmentsMatch(enchantments, lowerQuery);
                    }
                } catch (Throwable e) {
                    // Fallback: try using direct get
                    try {
                        Object component = stack.get(DataComponentTypes.ENCHANTMENTS);
                        if (component instanceof ItemEnchantmentsComponent) {
                            ItemEnchantmentsComponent enchantments = (ItemEnchantmentsComponent) component;
                            if (!enchantments.isEmpty()) {
                                return checkEnchantmentsMatch(enchantments, lowerQuery);
                            }
                        }
                    } catch (Throwable ignored) {
                        // Skip if both methods fail
                    }
                }
            }
        } catch (Exception e) {
            // If there's any issue accessing enchantments, just skip
            return false;
        }
        
        return false;
    }

    /**
     * Checks if any enchantments in the component match the query.
     * 
     * @param enchantments The ItemEnchantmentsComponent to check
     * @param lowerQuery The search query (already lowercase)
     * @return true if any enchantment matches
     */
    private static boolean checkEnchantmentsMatch(ItemEnchantmentsComponent enchantments, String lowerQuery) {
        for (RegistryEntry<Enchantment> enchantment : enchantments.getEnchantments()) {
            int level = enchantments.getLevel(enchantment);
            String enchantmentName = getEnchantmentName(enchantment);
            
            // Check if the search query matches the enchantment name
            if (enchantmentName.toLowerCase().contains(lowerQuery)) {
                return true;
            }
            
            // Also check "name level" format (e.g., "sharpness 3")
            String nameWithLevel = enchantmentName.toLowerCase() + " " + level;
            if (nameWithLevel.contains(lowerQuery)) {
                return true;
            }
            
            // Check for just the level number
            if (lowerQuery.equals(String.valueOf(level))) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Gets the display name of an enchantment.
     * 
     * @param enchantmentRef Reference to the enchantment
     * @return The enchantment name
     */
    private static String getEnchantmentName(RegistryEntry<Enchantment> enchantmentRef) {
        try {
            // Get the enchantment's registry key path
            Optional<String> key = enchantmentRef.getKey().map(k -> k.getValue().getPath());
            if (key.isPresent()) {
                return key.get(); // Returns like "sharpness", "protection", etc.
            }
        } catch (Exception e) {
            // Fallback
        }
        return "unknown";
    }
}


