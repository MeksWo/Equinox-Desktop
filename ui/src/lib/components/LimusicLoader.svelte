<script lang="ts">
	import { t } from '$lib/i18n.svelte';
	import { cn } from '$lib/utils';

	// Paint-only orbital ring loader (no transform layer) matching the Equinox eclipse mark.
	let { class: className = '' }: { class?: string } = $props();
</script>

<svg
	viewBox="0 0 200 200"
	role="status"
	aria-label={t('common.loading')}
	class={cn('size-12 shrink-0 text-primary', className)}
>
	<circle cx="100" cy="100" r="76" fill="none" stroke="currentColor" stroke-width="14" opacity="0.16" />
	<circle class="orbit" cx="100" cy="100" r="76" />
	<circle cx="100" cy="100" r="22" fill="currentColor" opacity="0.88" />
</svg>

<style>
	/* r = 76, circumference = 477.52 */
	.orbit {
		fill: none;
		stroke: currentColor;
		stroke-width: 14;
		stroke-linecap: round;
		stroke-dasharray: 120 357.52;
		animation: orbit-turn 1.05s linear infinite;
	}
	@keyframes orbit-turn {
		to {
			stroke-dashoffset: -477.52;
		}
	}
	@media (prefers-reduced-motion: reduce) {
		.orbit {
			animation: none;
			stroke-dasharray: 240 237.52;
		}
	}
</style>
