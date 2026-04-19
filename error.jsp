<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <title>Error - Smart Timetable</title>
    <style>
        body { font-family: Arial, sans-serif; background: #ffcccc; margin: 20px; }
        .error { background: #ff9999; color: #cc0000; padding: 20px; border: 3px solid #cc0000; border-radius: 5px; }
        pre { background: #f5f5f5; padding: 10px; overflow-x: auto; margin-top: 20px; }
        h1 { color: #cc0000; }
    </style>
</head>
<body>
    <h1>❌ Error Occurred</h1>
    
    <div class="error">
        <strong>Exception:</strong> <%= exception.getClass().getName() %><br>
        <strong>Message:</strong> <%= exception.getMessage() %><br>
    </div>
    
    <h2>Stack Trace:</h2>
    <pre><%
        if (exception != null) {
            java.io.StringWriter sw = new java.io.StringWriter();
            java.io.PrintWriter pw = new java.io.PrintWriter(sw);
            exception.printStackTrace(pw);
            out.println(sw.toString());
        }
    %></pre>
    
</body>
</html>
