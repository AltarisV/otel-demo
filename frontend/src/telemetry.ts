import { WebTracerProvider } from '@opentelemetry/sdk-trace-web'
import { SimpleSpanProcessor } from '@opentelemetry/sdk-trace-base'
import { OTLPTraceExporter } from '@opentelemetry/exporter-trace-otlp-http'
import { registerInstrumentations } from '@opentelemetry/instrumentation'
import { DocumentLoadInstrumentation } from '@opentelemetry/instrumentation-document-load'
import { FetchInstrumentation } from '@opentelemetry/instrumentation-fetch'
import { context, trace } from '@opentelemetry/api'
import { Resource } from '@opentelemetry/resources';
import { SemanticResourceAttributes } from '@opentelemetry/semantic-conventions';

const provider = new WebTracerProvider({
    resource: new Resource({
        [SemanticResourceAttributes.SERVICE_NAME]: 'otel-frontend',
    }),
});
const exporter = new OTLPTraceExporter({
    url: '/otlp/v1/traces'
})


provider.addSpanProcessor(new SimpleSpanProcessor(exporter))
provider.register()

registerInstrumentations({
    instrumentations: [
        new DocumentLoadInstrumentation(),
        new FetchInstrumentation({
            propagateTraceHeaderCorsUrls: [/^http:\/\/localhost:8080/],
            clearTimingResources: true
        })
    ]
})

export function withUXSpan<T>(name: string, fn: () => Promise<T>): Promise<T> {
    const tracer = trace.getTracer('frontend')
    const span = tracer.startSpan(name)
    return context.with(trace.setSpan(context.active(), span), async () => {
        try { return await fn() } finally { span.end() }
    })
}
