# Content Negotiation Notes

Spring MVC uses the request Accept header to choose a response representation.

| Request header | Expected response |
|---|---|
| Accept: application/json | JSON |
| Accept: application/xml | XML |

For XML support, add the Jackson XML data-format dependency compatible with the Jackson version managed by Spring Boot. Keep the same resource URL and let the HTTP header select the representation.

A PATCH request should use a partial-update DTO. A null field means no change; it must not erase an existing value.
