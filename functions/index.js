const functions = require("firebase-functions");
const admin = require("firebase-admin");
const axios = require('axios');

admin.initializeApp();

const spoonacularKey = "f138bda7b6494f42a17c1cd6ea8b1dfe";

/**
 * Emergency Fallback.
 */
function getEmergencyRecipes(ingredients, cuisineType = "All") {
    const main = ingredients[0] || "Chicken";
    return [{
        id: "backup_" + Date.now(),
        name: "Chef's " + main + " Specialty",
        description: "A delicious and healthy meal based on your current ingredients.",
        cuisine: cuisineType === "All" ? "International" : cuisineType,
        ingredients: ingredients.map(i => ({ name: i, amount: "to taste" })),
        instructions: ["Prepare your ingredients.", "Heat pan with oil.", "Cook everything thoroughly.", "Season and serve hot."],
        prepTime: 15, cookTime: 20, servings: 2,
        imageUrl: "https://images.unsplash.com/photo-1546069901-ba9599a7e63c",
        isAIGenerated: false, matchPercentage: 100, source: "emergency",
        calories: 400, protein: "25g", carbs: "40g", fat: "12g"
    }];
}

/**
 * Main Recipe Search.
 */
exports.suggestRecipes = functions.https.onCall(async (data, context) => {
    const ingredients = data.ingredients || [];
    const cuisineType = data.cuisine || "All";

    if (ingredients.length === 0) return { recipes: [] };

    try {
        // Step 1: Find Recipes
        const findResponse = await axios.get("https://api.spoonacular.com/recipes/findByIngredients", {
            params: { ingredients: ingredients.join(","), number: 10, apiKey: spoonacularKey, ignorePantry: true },
            timeout: 10000
        });

        const recipes = findResponse.data;
        if (!recipes || recipes.length === 0) {
            return { recipes: getEmergencyRecipes(ingredients, cuisineType) };
        }

        // Step 2: Get Details in parallel
        const detailPromises = recipes.slice(0, 6).map(async (recipe) => {
            try {
                const info = await axios.get(`https://api.spoonacular.com/recipes/${recipe.id}/information`, {
                    params: { apiKey: spoonacularKey, includeNutrition: true },
                    timeout: 6000
                });

                const usedCount = recipe.usedIngredientCount || 0;
                const missedCount = recipe.missedIngredientCount || 0;
                const total = usedCount + missedCount;

                return {
                    id: "spoon_" + info.data.id,
                    name: info.data.title,
                    description: (info.data.summary || "").replace(/<[^>]*>/g, "").substring(0, 150) + "...",
                    cuisine: info.data.cuisines[0] || "World",
                    allCuisines: info.data.cuisines || [],
                    ingredients: (info.data.extendedIngredients || []).map(i => ({ name: i.name, amount: i.original })),
                    instructions: info.data.analyzedInstructions[0]?.steps.map(s => s.step) || 
                                 (info.data.instructions || "").replace(/<[^>]*>/g, "").split(". ").filter(s => s.length > 5),
                    prepTime: info.data.preparationMinutes || 15,
                    cookTime: info.data.cookingMinutes || 25,
                    servings: info.data.servings || 4,
                    imageUrl: info.data.image || "",
                    isAIGenerated: false,
                    matchPercentage: total > 0 ? Math.round((usedCount / total) * 100) : 100,
                    source: "spoonacular",
                    calories: Math.round(info.data.nutrition?.nutrients?.find(n => n.name === "Calories")?.amount || 400),
                    protein: (info.data.nutrition?.nutrients?.find(n => n.name === "Protein")?.amount || 20) + "g",
                    carbs: (info.data.nutrition?.nutrients?.find(n => n.name === "Carbohydrates")?.amount || 50) + "g",
                    fat: (info.data.nutrition?.nutrients?.find(n => n.name === "Fat")?.amount || 15) + "g"
                };
            } catch (e) { return null; }
        });

        let results = (await Promise.all(detailPromises)).filter(r => r !== null);

        // SMART FILTERING: 
        // 1. Try to find recipes that match the chosen cuisine
        if (cuisineType !== "All") {
            const filtered = results.filter(r => 
                r.allCuisines.some(c => c.toLowerCase().includes(cuisineType.toLowerCase()))
            );
            
            // 2. If no exact cuisine matches found, DON'T return empty. 
            // Instead, show the recipes found for ingredients but keep their original cuisine.
            if (filtered.length > 0) {
                results = filtered;
            }
        }
        
        return { recipes: results.length > 0 ? results : getEmergencyRecipes(ingredients, cuisineType) };

    } catch (error) {
        return { recipes: getEmergencyRecipes(ingredients, cuisineType) };
    }
});

exports.setAdminRole = functions.https.onCall(async (data, context) => {
    const email = data.email;
    try {
        const user = await admin.auth().getUserByEmail(email);
        await admin.auth().setCustomUserClaims(user.uid, { admin: true });
        await admin.firestore().collection("users").document(user.uid).update({ isAdmin: true });
        return { message: `Success! ${email} is now an admin.` };
    } catch (error) {
        return { message: "Error: " + error.message };
    }
});
