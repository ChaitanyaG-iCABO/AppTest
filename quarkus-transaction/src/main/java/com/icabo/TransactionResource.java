package com.icabo;

import com.icabo.entity.Transaction;
import com.icabo.repository.TransactionRepository;
import com.icabo.service.GLDecisionTreeService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.logging.Logger;




@Path("/transactions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransactionResource {

    private static final Logger LOGGER = Logger.getLogger(TransactionResource.class.getName());
    @Inject
    TransactionRepository transactionRepo;

    @Inject
    GLDecisionTreeService glDecisionTreeService;
    
    @Inject
    com.icabo.repository.GLDecisionTreeRepository glDecisionTreeRepository;
    
    @Inject
    com.icabo.transaction.service.HandlerDecisionTreeService handlerDecisionTreeService;
    
    @Inject
    com.icabo.transaction.repository.HandlerDecisionTreeRepository handlerRepository;



    public static class TransactionRequest {
        public Long accountId;
        public String paymentType;
        public Double amount;
        public java.time.LocalDate transactionDate;
        
        // GL lookup attributes
        public String financialOperationType;
        public String productType;
        public String productCode;
        public String currency;
        public String balanceType;
    }

    @POST
    @Transactional
    //@Blocking
    public Response createTransaction(TransactionRequest req) {

        // Resolve GL code using DecisionTree (EXACT_MATCH strategy)
        // All 5 parameters are required: ProductCode, ProductType, FinancialOperationType, Currency, BalanceType
        String glCode = glDecisionTreeService.resolveGLCode(
            req.productCode,
            req.productType,
            req.financialOperationType,
            req.currency,
            req.balanceType
        );

        // Create and persist transaction
        Transaction tx = new Transaction();
        tx.setAccountId(req.accountId);
        tx.setPaymentType(req.paymentType);
        tx.setAmount(req.amount);
        tx.setTransactionDate(req.transactionDate);
        
        // Store GL lookup attributes
        tx.setFinancialOperationType(req.financialOperationType);
        tx.setProductType(req.productType);
        tx.setProductCode(req.productCode);
        tx.setCurrency(req.currency);
        tx.setBalanceType(req.balanceType);
        
        // Store resolved GL code
        tx.setGlCode(glCode);
        
        transactionRepo.persist(tx); // blocking
        return Response.status(Response.Status.CREATED).entity(tx).build();

                    
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        Transaction transaction = transactionRepo.findById(id);
        if (transaction == null) {
            return Response.status(Response.Status.NOT_FOUND)
            .entity(JsonMessage.of("Transaction with id " + id + " not found"))
            .build();
        }
        return Response.ok(transaction).build();
    }

    @GET
    @Path("/gl-tree")
    @Produces(MediaType.TEXT_PLAIN)
    public Response getGLTreeStructure() {
        try {
            // Get the decision tree definition
            com.icabo.rules.entity.DecisionTreeDefinition treeDef = 
                glDecisionTreeRepository.loadTreeDefinition("GL_ACCOUNT_MAPPING");
            
            // Build visual tree structure
            StringBuilder html = new StringBuilder();
            html.append("GL DECISION TREE STRUCTURE\n");
            html.append("=".repeat(100)).append("\n\n");
            html.append("Tree: GL_ACCOUNT_MAPPING\n");
            html.append("Strategy: EXACT_MATCH (all 5 levels required)\n");
            html.append("Levels: ProductCode → ProductType → FinancialOperationType → Currency → BalanceType → GL Code\n");
            html.append("\n").append("=".repeat(100)).append("\n\n");
            
            // Build the visual tree
            buildVisualTree(treeDef.getRoot(), html, 0);
            
            return Response.ok(html.toString()).build();
        } catch (Exception e) {
            return Response.ok("Error building tree structure: " + e.getMessage()).build();
        }
    }
    
    @GET
    @Path("/gl-tree-html")
    @Produces(MediaType.TEXT_HTML)
    public Response getGLTreeStructureHTML() {
        try {
            // Get the decision tree definition
            com.icabo.rules.entity.DecisionTreeDefinition treeDef = 
                glDecisionTreeRepository.loadTreeDefinition("GL_ACCOUNT_MAPPING");
            
            // Build HTML tree structure
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html>\n");
            html.append("<html><head>\n");
            html.append("<title>GL Decision Tree Structure</title>\n");
            html.append("<style>\n");
            html.append("body { font-family: 'Courier New', monospace; padding: 20px; background: #f5f5f5; }\n");
            html.append("h1 { color: #2c3e50; border-bottom: 3px solid #3498db; padding-bottom: 10px; }\n");
            html.append(".info { background: #ecf0f1; padding: 15px; border-left: 4px solid #3498db; margin: 20px 0; }\n");
            html.append(".tree { background: white; padding: 20px; border-radius: 5px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n");
            html.append(".product-code { color: #e74c3c; font-weight: bold; font-size: 16px; margin-top: 15px; }\n");
            html.append(".product-type { color: #8e44ad; font-weight: bold; margin-left: 20px; }\n");
            html.append(".fin-op { color: #2980b9; margin-left: 40px; }\n");
            html.append(".currency { color: #27ae60; margin-left: 60px; }\n");
            html.append(".balance-type { color: #f39c12; margin-left: 80px; }\n");
            html.append(".gl-code { color: #c0392b; font-weight: bold; background: #ffffcc; padding: 2px 8px; border-radius: 3px; margin-left: 100px; }\n");
            html.append(".level-label { font-weight: bold; color: #7f8c8d; }\n");
            html.append("</style>\n");
            html.append("</head><body>\n");
            
            html.append("<h1>🌳 GL Decision Tree Structure</h1>\n");
            
            html.append("<div class='info'>\n");
            html.append("<strong>Tree Name:</strong> GL_ACCOUNT_MAPPING<br>\n");
            html.append("<strong>Strategy:</strong> EXACT_MATCH (all 5 levels required)<br>\n");
            html.append("<strong>Hierarchy:</strong> ProductCode → ProductType → FinancialOperationType → Currency → BalanceType → GL Code\n");
            html.append("</div>\n");
            
            html.append("<div class='tree'>\n");
            buildVisualTreeHTML(treeDef.getRoot(), html, 0);
            html.append("</div>\n");
            
            html.append("</body></html>");
            
            return Response.ok(html.toString()).build();
        } catch (Exception e) {
            return Response.ok("<html><body><h1>Error</h1><p>" + e.getMessage() + "</p></body></html>").build();
        }
    }
    
    /**
     * Build visual tree structure recursively.
     */
    private void buildVisualTree(com.icabo.rules.entity.DecisionTreeNode node, StringBuilder sb, int depth) {
        if (node == null) return;
        
        // Skip root node
        if ("root".equals(node.getLevel())) {
            if (node.getChildren() != null) {
                for (com.icabo.rules.entity.DecisionTreeNode child : node.getChildren()) {
                    buildVisualTree(child, sb, depth);
                }
            }
            return;
        }
        
        // Indent based on depth
        String indent = "    ".repeat(depth);
        String connector = depth > 0 ? "└── " : "";
        
        // Format node based on level
        String levelName = node.getLevel();
        List<Object> matchValues = node.getMatchValues();
        String value = matchValues != null && !matchValues.isEmpty() ? matchValues.get(0).toString() : "N/A";
        
        // If it's a leaf node, show the GL code
        if (node.isLeaf()) {
            sb.append(indent).append(connector)
              .append(String.format("%-20s → GL Code: %s", value, node.getLeafValue()))
              .append("\n");
        } else {
            // Format based on level with proper labels
            String label = switch(levelName) {
                case "ProductCode" -> "ProductCode: " + value;
                case "ProductType" -> "ProductType: " + value;
                case "FinancialOperationType" -> "FinancialOp: " + value;
                case "Currency" -> "Currency: " + value;
                case "BalanceType" -> "BalanceType: " + value;
                default -> levelName + ": " + value;
            };
            
            sb.append(indent).append(connector).append(label).append("\n");
            
            // Process children
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                for (com.icabo.rules.entity.DecisionTreeNode child : node.getChildren()) {
                    buildVisualTree(child, sb, depth + 1);
                }
            }
        }
    }
    
    /**
     * Build visual tree structure in HTML format.
     */
    private void buildVisualTreeHTML(com.icabo.rules.entity.DecisionTreeNode node, StringBuilder sb, int depth) {
        if (node == null) return;
        
        // Skip root node
        if ("root".equals(node.getLevel())) {
            if (node.getChildren() != null) {
                for (com.icabo.rules.entity.DecisionTreeNode child : node.getChildren()) {
                    buildVisualTreeHTML(child, sb, depth);
                }
            }
            return;
        }
        
        // Get node details
        String levelName = node.getLevel();
        List<Object> matchValues = node.getMatchValues();
        String value = matchValues != null && !matchValues.isEmpty() ? matchValues.get(0).toString() : "N/A";
        
        // If it's a leaf node, show the GL code
        if (node.isLeaf()) {
            sb.append("<div class='gl-code'>")
              .append("└── ")
              .append(value)
              .append(" → <strong>GL Code: ")
              .append(node.getLeafValue())
              .append("</strong></div>\n");
        } else {
            // Format based on level with proper CSS classes
            String cssClass = switch(levelName) {
                case "ProductCode" -> "product-code";
                case "ProductType" -> "product-type";
                case "FinancialOperationType" -> "fin-op";
                case "Currency" -> "currency";
                case "BalanceType" -> "balance-type";
                default -> "";
            };
            
            String label = switch(levelName) {
                case "ProductCode" -> "📦 ProductCode: " + value;
                case "ProductType" -> "├─ ProductType: " + value;
                case "FinancialOperationType" -> "  ├─ FinancialOp: " + value;
                case "Currency" -> "    ├─ Currency: " + value;
                case "BalanceType" -> "      ├─ BalanceType: " + value;
                default -> levelName + ": " + value;
            };
            
            sb.append("<div class='").append(cssClass).append("'>")
              .append(label)
              .append("</div>\n");
            
            // Process children
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                for (com.icabo.rules.entity.DecisionTreeNode child : node.getChildren()) {
                    buildVisualTreeHTML(child, sb, depth + 1);
                }
            }
        }
    }

    // ==============================================================================
    // GL Code Resolution API - Validate DecisionTree without creating transaction
    // ==============================================================================
    
    /**
     * Validate GL code resolution using DecisionTree.
     * Supports both EXACT_MATCH and BEST_MATCH strategies.
     * 
     * Request format:
     * {
     *   "type": "decisionTree",
     *   "treeName": "GL_ACCOUNT_MAPPING",
     *   "matchingStrategy": "EXACT_MATCH" | "BEST_MATCH",
     *   "inputValues": {
     *     "productCode": "3500",
     *     "productType": "TermDeposit",
     *     "financialOperationType": "Clearing",
     *     "currency": "USD",
     *     "balanceType": "PrincipalBalance"
     *   }
     * }
     */
    @POST
    @Path("/gl-validate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response validateGLCode(java.util.Map<String, Object> request) {
        try {
            // Parse matching strategy (default to EXACT_MATCH)
            String strategyStr = (String) request.get("matchingStrategy");
            boolean useExactMatch = strategyStr == null || "EXACT_MATCH".equalsIgnoreCase(strategyStr);
            
            // Get input values
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> inputValues = (java.util.Map<String, Object>) request.get("inputValues");
            
            if (inputValues == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(java.util.Map.of("error", "Missing 'inputValues' field"))
                    .build();
            }
            
            String productCode = (String) inputValues.get("productCode");
            String productType = (String) inputValues.get("productType");
            String financialOperationType = (String) inputValues.get("financialOperationType");
            String currency = (String) inputValues.get("currency");
            String balanceType = (String) inputValues.get("balanceType");
            
            // Resolve GL code using the appropriate strategy
            String glCode;
            String matchType;
            
            if (useExactMatch) {
                glCode = glDecisionTreeService.resolveGLCode(
                    productCode, productType, financialOperationType, currency, balanceType
                );
                matchType = "EXACT_MATCH";
                
                // Build response for EXACT_MATCH
                boolean found = glCode != null;
                
                return Response.ok(java.util.Map.of(
                    "success", found,
                    "glCode", found ? glCode : "NOT_FOUND",
                    "matchType", matchType,
                    "message", found ? "GL code resolved successfully" : "No exact match found",
                    "inputValues", inputValues
                )).build();
                
            } else {
                // For BEST_MATCH, get detailed result
                com.icabo.rules.entity.DecisionTreeResult detailedResult = 
                    glDecisionTreeService.resolveGLCodeDetailed(
                        productCode, productType, financialOperationType, currency, balanceType
                    );
                
                glCode = (String) detailedResult.getValue();
                matchType = "BEST_MATCH";
                
                // Build response with detailed match information
                return Response.ok(java.util.Map.of(
                    "success", detailedResult.isSuccess(),
                    "glCode", glCode != null ? glCode : "NOT_FOUND",
                    "matchType", detailedResult.getMatchType(),
                    "matchedDepth", detailedResult.getMatchedDepth(),
                    "matchedPath", detailedResult.getMatchedPath(),
                    "message", detailedResult.isSuccess() ? "GL code resolved successfully" : detailedResult.getErrorMessage(),
                    "inputValues", inputValues
                )).build();
            }
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(java.util.Map.of("error", e.getMessage()))
                .build();
        }
    }
    
    /**
     * Handler resolution endpoint.
     * Resolves handler implementation based on qualifiers (product_type, type, subtype, accountorgunit).
     * Supports NULL qualifiers for fallback/default matching.
     * 
     * Examples:
     * - All NULL → Returns AlertHandlerIMPL (most generic)
     * - ProductType=TermDeposit, others NULL → Returns TDAlertHandlerImpl
     * - All specified → Returns most specific handler
     */
    @POST
    @Path("/handler-resolve")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response resolveHandler(java.util.Map<String, Object> request) {
        try {
            LOGGER.info("=== START Handler Resolution Request ===");
            
            // Get input values
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> inputValues = (java.util.Map<String, Object>) request.get("inputValues");
            
            if (inputValues == null) {
                LOGGER.warning("Missing 'inputValues' field in request");
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(java.util.Map.of("error", "Missing 'inputValues' field"))
                    .build();
            }
            
            // Extract handler-specific input values
            String productType = (String) inputValues.get("productType");
            String type = (String) inputValues.get("type");
            String subtype = (String) inputValues.get("subtype");
            String accountorgunit = (String) inputValues.get("accountorgunit");
            
            LOGGER.info("Input values - ProductType: [" + productType + "], Type: [" + type + "], Subtype: [" + subtype + "], AccountOrgUnit: [" + accountorgunit + "]");
            
            com.icabo.rules.entity.DecisionTreeResult result = 
                handlerDecisionTreeService.resolveHandlerDetailed(
                    productType,
                    type,
                    subtype,
                    accountorgunit
                );
            
            LOGGER.info("Result - Value: [" + result.getValue() + "], MatchType: [" + result.getMatchType() + "], Depth: [" + result.getMatchedDepth() + "], Success: [" + result.isSuccess() + "]");
            
            // Build input values map (allows nulls)
            java.util.Map<String, Object> inputValuesMap = new java.util.HashMap<>();
            inputValuesMap.put("productType", productType);
            inputValuesMap.put("type", type);
            inputValuesMap.put("subtype", subtype);
            inputValuesMap.put("accountorgunit", accountorgunit);
            
            // Build response map
            java.util.Map<String, Object> responseMap = new java.util.HashMap<>();
            responseMap.put("success", result.isSuccess());
            responseMap.put("handlerImpl", result.getValue() != null ? result.getValue() : "NOT_FOUND");
            responseMap.put("matchType", result.getMatchType());
            responseMap.put("matchedDepth", result.getMatchedDepth());
            responseMap.put("matchedPath", result.getMatchedPath());
            responseMap.put("message", result.isSuccess() ? "Handler resolved successfully" : result.getErrorMessage());
            responseMap.put("inputValues", inputValuesMap);
            
            LOGGER.info("=== END Handler Resolution Request ===");
            return Response.ok(responseMap).build();
            
        } catch (Exception e) {
            LOGGER.severe("ERROR in handler resolution: " + e.getMessage());
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(java.util.Map.of("error", e.getMessage()))
                .build();
        }
    }

    // small helper class for simple JSON message responses
    public static class JsonMessage {
        public String message;
        public JsonMessage(String message) {
            this.message = message;
        }
        public static JsonMessage of(String msg) { return new JsonMessage(msg); }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
    
    /**
     * Debug endpoint to check handler rules count.
     */
    @GET
    @Path("/debug/handler-rules")
    @Produces(MediaType.APPLICATION_JSON)
    public Response debugHandlerRules() {
        try {
            long count = handlerRepository.count();
            java.util.List<com.icabo.transaction.repository.HandlerRuleEntity> rules = 
                handlerRepository.findAll().list();
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            response.put("count", count);
            response.put("rules", rules);
            response.put("message", "Handler rules count: " + count);
            
            return Response.ok(response).build();
        } catch (Exception e) {
            java.util.Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorResponse)
                .build();
        }
    }
    
    /**
     * Debug endpoint to reload handler tree and show debug info.
     */
    @GET
    @Path("/debug/reload-handler-tree")
    @Produces(MediaType.APPLICATION_JSON)
    public Response debugReloadHandlerTree() {
        try {
            com.icabo.rules.entity.DecisionTreeDefinition treeDef = 
                handlerRepository.reloadTree("HANDLER_MATCHING");
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            response.put("treeName", treeDef.getTreeName());
            response.put("treeType", treeDef.getTreeType());
            response.put("levels", treeDef.getMatchingLevels());
            response.put("globalDefault", treeDef.getGlobalDefault());
            response.put("rootHasChildren", treeDef.getRoot() != null && treeDef.getRoot().getChildren() != null);
            if (treeDef.getRoot() != null && treeDef.getRoot().getChildren() != null) {
                response.put("rootChildrenCount", treeDef.getRoot().getChildren().size());
            }
            response.put("message", "Tree reloaded successfully");
            
            return Response.ok(response).build();
        } catch (Exception e) {
            java.util.Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorResponse)
                .build();
        }
    }
}
