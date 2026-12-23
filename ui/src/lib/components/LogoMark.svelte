<script module lang="ts">
	// Equinox eclipse emblem geometry in a 200x200 viewport.
	export const ECLIPSE_RING_R = 76;
	export const NOTE =
		'M100 32a68 68 0 1 0 0 136a68 68 0 0 0 0-136zm18 18a52 52 0 1 1 0 104a42 42 0 0 0 0-104z';
</script>

<script lang="ts">
	// The Equinox emblem in one colour (`currentColor`) for cover placeholders and empty states.
	let { class: className = '' }: { class?: string } = $props();
</script>

<svg viewBox="0 0 200 200" fill="none" aria-hidden="true" class={className}>
	<circle cx="100" cy="100" r={ECLIPSE_RING_R} stroke="currentColor" stroke-width="14" />
	<circle cx="116" cy="100" r="46" fill="currentColor" opacity="0.92" />
</svg>
