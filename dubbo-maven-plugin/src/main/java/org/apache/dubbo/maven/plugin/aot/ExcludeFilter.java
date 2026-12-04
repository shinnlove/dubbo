/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.dubbo.maven.plugin.aot;

import org.apache.maven.artifact.Artifact;

import java.util.Arrays;
import java.util.List;

/**
 * 预编译元数据中的过滤器。
 * 承接 {@link org.apache.dubbo.maven.plugin.aot.DependencyFilter} 的约定。
 *
 * An {DependencyFilter} that filters out any artifact matching an {@link Exclude}.
 */
public class ExcludeFilter extends DependencyFilter {

	/**
	 * 沿用本类的构造流程，以 {@code Arrays.asList(excludes)} 作为委托参数。
	 */
	public ExcludeFilter(Exclude... excludes) {
		this(Arrays.asList(excludes));
	}

	/**
	 * 将 {@code excludes} 传给父类构造器。
	 */
	public ExcludeFilter(List<Exclude> excludes) {
		super(excludes);
	}

	@Override
	protected boolean filter(Artifact artifact) {
		for (FilterableDependency dependency : getFilters()) {
			if (equals(artifact, dependency)) {
				return true;
			}
		}
		return false;
	}

}
